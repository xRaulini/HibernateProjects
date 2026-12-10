## JDBC frente a EntityTransaction

En JDBC la transacción se controla con la Connection: se pone
setAutoCommit(false) y después commit() o rollback().

En JPA se usa EntityTransaction, que se obtiene del EntityManager:
begin(), commit() y rollback().

La idea es la misma (todo o nada), pero en JDBC escribía el SQL a mano
y con Hibernate basta con modificar los objetos: él genera los UPDATE.