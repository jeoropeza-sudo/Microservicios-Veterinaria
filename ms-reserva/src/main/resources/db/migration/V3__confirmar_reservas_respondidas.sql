UPDATE reservas
SET estado = 'CONFIRMADA'
WHERE respuesta IS NOT NULL
  AND TRIM(respuesta) <> '';
