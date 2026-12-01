# language: es
Característica: Procesamiento de pedidos

  Esquema del escenario: Calcular pedido exitoso con descuento
    Dado el producto "<producto>" con stock de 10 unidades
    Cuando solicito <cantidad> unidades de "<producto>" a precio <precio> con <descuento>% de descuento
    Entonces el total final es <total> y el envio gratis es "<envioGratis>"

    Ejemplos:
      | producto   | cantidad | precio | descuento | total  | envioGratis |
      | MOUSE-02   | 1        | 20000  | 15        | 17000  | no          |
      | TECLADO-03 | 2        | 30000  | 10        | 54000  | si          |
      | LAPTOP-01  | 1        | 250000 | 10        | 225000 | si          |

  Escenario: Rechazar pedido sin stock suficiente
    Dado el producto "LAPTOP-01" con stock de 2 unidades
    Cuando solicito 5 unidades de "LAPTOP-01" a precio 250000 con 0% de descuento
    Entonces el pedido es rechazado por falta de stock