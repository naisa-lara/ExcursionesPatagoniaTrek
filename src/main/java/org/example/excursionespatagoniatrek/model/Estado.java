package org.example.excursionespatagoniatrek.model;

public enum Estado {
    RESERVADA("Reservada"),
    CONFIRMADA("Confirmada"),
    REALIZADA("Realizada"),
    EVALUADA("Evaluada");

    private final String texto;
        Estado(String texto) {
            this.texto = texto;
        }
        public Estado siguiente() {
            Estado[] todos = values();
            int posicionSiguiente = ordinal() + 1;
            if(posicionSiguiente >= todos.length) {
                return null;
            }
            return todos[posicionSiguiente];
        }
        @Override
        public String toString() {
            return texto;
        }
}
