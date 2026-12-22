#!/usr/bin/env bash
# =====================================================================================
# #37 · Batería de consultas para la búsqueda avanzada del banco de preguntas.
#
# Uso:  1) ./mvnw spring-boot:run            (perfil dev, H2 recién cargada con el DataSeed)
#       2) ./scripts/probar-busqueda-preguntas.sh
#
# Los resultados esperados salen del DataSeed (bloque "#37 (David)"): 11 preguntas,
#   p1-p4 TEMA_1 (hace 60 días) · p5-p6 TEMA_3 (hace 15) · p7-p8 TEMA_4 (hace 5)
#   p9 TEMA_8 · p10 TEMA_6 múltiple · p11 TEMA_10 (las tres huérfanas, de hoy)
#   múltiples: p7 y p10 · en 2 tests: p1, p3, p5 y p7
# Si has creado o borrado preguntas a mano, reinicia el back antes de lanzarlo.
#
# Necesita curl, jq y el date de GNU (Linux).
# =====================================================================================
set -u
RESP=$(mktemp)
trap 'rm -f "$RESP"' EXIT
BASE="${BASE:-http://localhost:8080}"
OK=0
KO=0

verde() { printf '\033[32m%s\033[0m' "$1"; }
rojo()  { printf '\033[31m%s\033[0m' "$1"; }

login() {
  curl -s -X POST "$BASE/auth/login" -H 'Content-Type: application/json' \
       -d "{\"username\":\"$1\",\"password\":\"$2\"}" | jq -r '.token'
}

# comprobar "descripción" MÉTODO ruta token estado_esperado [filtro_jq valor_esperado] [cuerpo_json]
comprobar() {
  local desc="$1" metodo="$2" ruta="$3" token="$4" estado="$5" filtro="${6:-}" esperado="${7:-}" cuerpo="${8:-}"
  local args=(-s -o "$RESP" -w '%{http_code}' -X "$metodo" "$BASE$ruta")
  [[ -n "$token" ]] && args+=(-H "Authorization: Bearer $token")
  [[ -n "$cuerpo" ]] && args+=(-H 'Content-Type: application/json' -d "$cuerpo")
  local codigo
  codigo=$(curl "${args[@]}")

  local real=""
  [[ -n "$filtro" ]] && real=$(jq -r "$filtro" "$RESP" 2>/dev/null)

  if [[ "$codigo" == "$estado" && ( -z "$filtro" || "$real" == "$esperado" ) ]]; then
    OK=$((OK + 1)); printf '%s %s\n' "$(verde ' OK ')" "$desc"
  else
    KO=$((KO + 1)); printf '%s %s\n' "$(rojo 'FALLA')" "$desc"
    printf '       %s %s -> HTTP %s (esperado %s)' "$metodo" "$ruta" "$codigo" "$estado"
    [[ -n "$filtro" ]] && printf ' · %s = %s (esperado %s)' "$filtro" "$real" "$esperado"
    printf '\n       %s\n' "$(head -c 300 "$RESP")"
  fi
}

seccion() { printf '\n\033[1m== %s ==\033[0m\n' "$1"; }

# ------------------------------------------------------------------ preparación
ADMIN=$(login admin admin1234)
USER=$(login user user1234)
if [[ -z "$ADMIN" || "$ADMIN" == "null" ]]; then
  echo "No se ha podido hacer login en $BASE: ¿está arrancado el back?"; exit 1
fi
etiqueta() { curl -s "$BASE/etiquetas" -H "Authorization: Bearer $ADMIN" | jq -r ".[] | select(.nombre==\"$1\") | .id"; }
ESTATUTO=$(etiqueta "Estatuto de Andalucía")
DIFICIL=$(etiqueta "Difícil")
FACIL=$(etiqueta "Fácil")
MEDIO=$(etiqueta "Medio")
HOY=$(date +%F)
HACE_10=$(date -d '-10 days' +%F)
HACE_15=$(date -d '-15 days' +%F)
HACE_30=$(date -d '-30 days' +%F)
T='.totalElements'

# ------------------------------------------------------------------ sin filtros
seccion "Sin filtros"
comprobar "Todo el banco (total de la cabecera de A6)"      GET "/preguntas"                 "$ADMIN" 200 "$T" 11
comprobar "Cada pregunta trae tema, tipo y vecesUsada"     GET "/preguntas?size=50"         "$ADMIN" 200 \
          '[.content[] | select(.tema.codigo and .tipo and (.vecesUsada|type=="number"))] | length' 11

# ------------------------------------------------------------------ texto
seccion "Texto (sin mayúsculas ni tildes)"
comprobar "texto=constitucion"                              GET "/preguntas?texto=constitucion"            "$ADMIN" 200 "$T" 4
comprobar "texto=CONSTITUCIÓN (mayúsculas y tilde)"         GET "/preguntas?texto=CONSTITUCI%C3%93N"       "$ADMIN" 200 "$T" 4
comprobar "texto=andalucia"                                 GET "/preguntas?texto=andalucia"               "$ADMIN" 200 "$T" 5
comprobar "texto que no existe"                             GET "/preguntas?texto=zzzz"                    "$ADMIN" 200 "$T" 0
comprobar "texto vacío = sin filtro"                        GET "/preguntas?texto="                        "$ADMIN" 200 "$T" 11

# ------------------------------------------------------------------ tema
seccion "Tema"
comprobar "tema=TEMA_1"                                     GET "/preguntas?tema=TEMA_1"     "$ADMIN" 200 "$T" 4
comprobar "tema=TEMA_3"                                     GET "/preguntas?tema=TEMA_3"     "$ADMIN" 200 "$T" 2
comprobar "tema=TEMA_10"                                    GET "/preguntas?tema=TEMA_10"    "$ADMIN" 200 "$T" 1
comprobar "tema=TEMA_2 (sin preguntas)"                     GET "/preguntas?tema=TEMA_2"     "$ADMIN" 200 "$T" 0

# ------------------------------------------------------------------ etiquetas
seccion "Etiquetas (OR)"
comprobar "etiquetas=Estatuto"                              GET "/preguntas?etiquetas=$ESTATUTO"            "$ADMIN" 200 "$T" 4
comprobar "etiquetas=Fácil"                                 GET "/preguntas?etiquetas=$FACIL"               "$ADMIN" 200 "$T" 4
comprobar "etiquetas=Estatuto,Difícil (p7 no se repite)"    GET "/preguntas?etiquetas=$ESTATUTO,$DIFICIL"   "$ADMIN" 200 "$T" 5
comprobar "etiquetas=Estatuto&etiquetas=Difícil (repetido)" GET "/preguntas?etiquetas=$ESTATUTO&etiquetas=$DIFICIL" "$ADMIN" 200 "$T" 5
comprobar "etiqueta que no existe"                          GET "/preguntas?etiquetas=999999"               "$ADMIN" 200 "$T" 0

# ------------------------------------------------------------------ tipo
seccion "Tipo"
comprobar "tipo=MULTIPLE"                                   GET "/preguntas?tipo=MULTIPLE"   "$ADMIN" 200 "$T" 2
comprobar "tipo=UNICA"                                      GET "/preguntas?tipo=UNICA"      "$ADMIN" 200 "$T" 9
comprobar "tipo=MULTIPLE devuelve solo múltiples"           GET "/preguntas?tipo=MULTIPLE"   "$ADMIN" 200 \
          '[.content[] | select(.multiple)] | length' 2

# ------------------------------------------------------------------ estado y usos
seccion "Estado y usos"
comprobar "estado=HUERFANA"                                 GET "/preguntas?estado=HUERFANA" "$ADMIN" 200 "$T" 3
comprobar "estado=USADA"                                    GET "/preguntas?estado=USADA"    "$ADMIN" 200 "$T" 8
comprobar "huérfanas con vecesUsada = 0"                    GET "/preguntas?estado=HUERFANA" "$ADMIN" 200 \
          '[.content[].vecesUsada] | max' 0
comprobar "minUsos=0 no filtra"                             GET "/preguntas?minUsos=0"       "$ADMIN" 200 "$T" 11
comprobar "minUsos=1"                                       GET "/preguntas?minUsos=1"       "$ADMIN" 200 "$T" 8
comprobar "minUsos=2"                                       GET "/preguntas?minUsos=2"       "$ADMIN" 200 "$T" 4
comprobar "minUsos=3"                                       GET "/preguntas?minUsos=3"       "$ADMIN" 200 "$T" 0

# ------------------------------------------------------------------ fechas
seccion "Fecha de actualización (ambas incluidas)"
comprobar "desde=hoy"                                       GET "/preguntas?desde=$HOY"                       "$ADMIN" 200 "$T" 3
comprobar "desde=hace 10 días"                              GET "/preguntas?desde=$HACE_10"                   "$ADMIN" 200 "$T" 5
comprobar "desde=hasta=hace 15 días (el mismo día)"         GET "/preguntas?desde=$HACE_15&hasta=$HACE_15"    "$ADMIN" 200 "$T" 2
comprobar "hasta=hace 30 días"                              GET "/preguntas?hasta=$HACE_30"                   "$ADMIN" 200 "$T" 4

# ------------------------------------------------------------------ combinaciones
seccion "Combinaciones"
comprobar "tema=TEMA_1 + minUsos=2"                         GET "/preguntas?tema=TEMA_1&minUsos=2"                 "$ADMIN" 200 "$T" 2
comprobar "estado=USADA + tipo=MULTIPLE"                    GET "/preguntas?estado=USADA&tipo=MULTIPLE"            "$ADMIN" 200 "$T" 1
comprobar "texto=constitucion + etiquetas=Medio"            GET "/preguntas?texto=constitucion&etiquetas=$MEDIO"   "$ADMIN" 200 "$T" 1
comprobar "etiquetas=Estatuto + desde=hace 10 días"         GET "/preguntas?etiquetas=$ESTATUTO&desde=$HACE_10"    "$ADMIN" 200 "$T" 2
comprobar "A6c: huérfana + minUsos=2 = 0 resultados (200)"  GET "/preguntas?estado=HUERFANA&minUsos=2"             "$ADMIN" 200 "$T" 0

# ------------------------------------------------------------------ orden
seccion "Orden"
comprobar "por defecto: la más antigua (TEMA_1) al final"   GET "/preguntas?size=50"                       "$ADMIN" 200 '.content[-1].tema.codigo' TEMA_1
comprobar "por defecto: las de hoy primero"                 GET "/preguntas?size=50"                       "$ADMIN" 200 '.content[0].fechaActualizacion[0:10]' "$HOY"
comprobar "sort=fechaActualizacion,asc"                     GET "/preguntas?sort=fechaActualizacion,asc"   "$ADMIN" 200 '.content[0].tema.codigo' TEMA_1
comprobar "sort=vecesUsada,desc: primero 2 usos"            GET "/preguntas?sort=vecesUsada,desc&size=50"  "$ADMIN" 200 '.content[0].vecesUsada' 2
comprobar "sort=vecesUsada,desc: último 0 usos"             GET "/preguntas?sort=vecesUsada,desc&size=50"  "$ADMIN" 200 '.content[-1].vecesUsada' 0
comprobar "sort=vecesUsada,asc: primero 0 usos"             GET "/preguntas?sort=vecesUsada,asc"           "$ADMIN" 200 '.content[0].vecesUsada' 0
comprobar "sort=tema,asc: TEMA_10 al final, no 2º"          GET "/preguntas?sort=tema,asc&size=50"         "$ADMIN" 200 '[.content[].tema.numero] | join(",")' "1,1,1,1,3,3,4,4,6,8,10"
comprobar "sort=tema,desc: TEMA_10 el primero"              GET "/preguntas?sort=tema,desc"                "$ADMIN" 200 '.content[0].tema.numero' 10
comprobar "sort=enunciado,asc responde 200"                 GET "/preguntas?sort=enunciado,asc"            "$ADMIN" 200 "$T" 11
comprobar "orden + filtro: TEMA_1 por usos desc"            GET "/preguntas?tema=TEMA_1&sort=vecesUsada,desc" "$ADMIN" 200 '[.content[].vecesUsada] | join(",")' "2,2,1,1"

# ------------------------------------------------------------------ paginación
seccion "Paginación"
comprobar "size=5: 5 elementos"                             GET "/preguntas?size=5"          "$ADMIN" 200 '.content | length' 5
comprobar "size=5: 3 páginas"                               GET "/preguntas?size=5"          "$ADMIN" 200 '.totalPages' 3
comprobar "page=2&size=5: la última tiene 1"                GET "/preguntas?page=2&size=5"   "$ADMIN" 200 '.content | length' 1
comprobar "page=2&size=5: last=true"                        GET "/preguntas?page=2&size=5"   "$ADMIN" 200 '.last' true
comprobar "size=500 se limita a 50"                         GET "/preguntas?size=500"        "$ADMIN" 200 '.size' 50
comprobar "filtro + paginación: total no se duplica"        GET "/preguntas?etiquetas=$ESTATUTO,$DIFICIL&size=2" "$ADMIN" 200 "$T" 5

# ------------------------------------------------------------------ errores
seccion "Errores 400 (Problem Details)"
comprobar "sort por campo no permitido"                     GET "/preguntas?sort=explicacion,asc"            "$ADMIN" 400 '.type' "https://opify.dam/errores/peticion-incorrecta"
comprobar "sort por id (tampoco permitido)"                 GET "/preguntas?sort=id,desc"                    "$ADMIN" 400
comprobar "desde posterior a hasta"                         GET "/preguntas?desde=2026-12-10&hasta=2026-12-01" "$ADMIN" 400 '.status' 400
comprobar "minUsos negativo"                                GET "/preguntas?minUsos=-1"                      "$ADMIN" 400 '.errores[0].campo' minUsos
comprobar "minUsos no numérico"                             GET "/preguntas?minUsos=muchos"                  "$ADMIN" 400
comprobar "tipo desconocido"                                GET "/preguntas?tipo=FOO"                        "$ADMIN" 400
comprobar "estado desconocido"                              GET "/preguntas?estado=PERDIDA"                  "$ADMIN" 400
comprobar "tema desconocido"                                GET "/preguntas?tema=TEMA_99"                    "$ADMIN" 400
comprobar "fecha mal escrita"                               GET "/preguntas?desde=2026-13-45"                "$ADMIN" 400
comprobar "etiquetas no numéricas"                          GET "/preguntas?etiquetas=abc"                   "$ADMIN" 400

# ------------------------------------------------------------------ seguridad y temas
seccion "Seguridad y /temas"
comprobar "/preguntas sin token = 401"                      GET "/preguntas"   ""       401
comprobar "/preguntas como USER = 403"                      GET "/preguntas"   "$USER"  403
comprobar "/temas como USER = 10 temas"                     GET "/temas"       "$USER"  200 'length' 10
comprobar "/temas ordenados por número"                     GET "/temas"       "$USER"  200 '[.[].numero] | join(",")' "1,2,3,4,5,6,7,8,9,10"
comprobar "/temas trae codigo y nombre"                     GET "/temas"       "$USER"  200 '.[0].codigo + " · " + .[0].nombre' "TEMA_1 · La Constitución Española de 1978"
comprobar "/temas sin token = 401"                          GET "/temas"       ""       401

# ------------------------------------------------------------------ CRUD con tema y etiquetas
seccion "Crear / editar / borrar con tema y etiquetas"
NUEVA_ETQ=$(curl -s -X POST "$BASE/etiquetas" -H "Authorization: Bearer $ADMIN" -H 'Content-Type: application/json' \
            -d '{"nombre":"Prueba #37","color":"AZUL"}' | jq -r '.id')
OPCIONES='"opciones":[{"texto":"Sí","correcta":true},{"texto":"No","correcta":false}]'

comprobar "POST sin tema = 400 (campo tema)"                POST "/preguntas" "$ADMIN" 400 '.errores[0].campo' tema \
          "{\"enunciado\":\"Sin tema\",$OPCIONES}"
comprobar "POST con etiqueta inexistente = 400"             POST "/preguntas" "$ADMIN" 400 '' '' \
          "{\"enunciado\":\"Etiqueta mala\",\"tema\":\"TEMA_7\",\"etiquetaIds\":[999999],$OPCIONES}"
comprobar "POST con tema mal escrito = 400"                 POST "/preguntas" "$ADMIN" 400 '' '' \
          "{\"enunciado\":\"Tema malo\",\"tema\":\"TEMA_99\",$OPCIONES}"
comprobar "POST con tema y etiqueta = 201"                  POST "/preguntas" "$ADMIN" 201 '.tema.codigo + "|" + .etiquetas[0].nombre + "|" + (.vecesUsada|tostring)' "TEMA_7|Prueba #37|0" \
          "{\"enunciado\":\"Pregunta de prueba de la issue treinta y siete\",\"tema\":\"TEMA_7\",\"etiquetaIds\":[$NUEVA_ETQ],$OPCIONES}"
NUEVA=$(jq -r '.id' "$RESP")
comprobar "la nueva trae fecha de hoy"                      GET "/preguntas/$NUEVA" "$ADMIN" 200 '.fechaActualizacion[0:10]' "$HOY"
comprobar "aparece al filtrar por su tema"                  GET "/preguntas?tema=TEMA_7" "$ADMIN" 200 "$T" 1
comprobar "aparece al filtrar por su etiqueta"              GET "/preguntas?etiquetas=$NUEVA_ETQ" "$ADMIN" 200 "$T" 1
comprobar "ahora hay 4 huérfanas"                           GET "/preguntas?estado=HUERFANA" "$ADMIN" 200 "$T" 4
comprobar "borrar su etiqueta = 409 (está en una pregunta)" DELETE "/etiquetas/$NUEVA_ETQ" "$ADMIN" 409 '.detail' "No se puede borrar una etiqueta que está en alguna pregunta"
comprobar "PUT cambia tema y quita etiquetas"               PUT "/preguntas/$NUEVA" "$ADMIN" 200 '.tema.codigo + "|" + (.etiquetas|length|tostring)' "TEMA_9|0" \
          "{\"enunciado\":\"Pregunta de prueba de la issue treinta y siete\",\"tema\":\"TEMA_9\",\"etiquetaIds\":[],$OPCIONES}"
comprobar "ya no sale en TEMA_7"                            GET "/preguntas?tema=TEMA_7" "$ADMIN" 200 "$T" 0
comprobar "DELETE de la pregunta = 204"                     DELETE "/preguntas/$NUEVA" "$ADMIN" 204
comprobar "ya sin uso, la etiqueta se borra = 204"          DELETE "/etiquetas/$NUEVA_ETQ" "$ADMIN" 204
comprobar "el banco vuelve a 11"                            GET "/preguntas" "$ADMIN" 200 "$T" 11

# ------------------------------------------------------------------ resumen
printf '\n\033[1mResultado:\033[0m %s, %s\n' "$(verde "$OK correctas")" "$( ((KO > 0)) && rojo "$KO fallidas" || echo "0 fallidas")"
exit $((KO > 0))
