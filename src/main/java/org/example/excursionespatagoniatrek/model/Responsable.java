package org.example.excursionespatagoniatrek.model;

    public class Responsable {
        private final String documento;
        private String nombreCompleto;
        private String pais;

        public Responsable(String documento, String nombreCompleto, String pais) {
            if (documento == null || !documento.trim().matches("[A-Za-z0-9.\\-]{5,20}")) {
                throw new IllegalArgumentException("El documento debe tener entre 5 y 20 caracteres.");
            }
            this.documento = documento.trim();
            setNombreCompleto(nombreCompleto);
            setPais(pais);
        }
        public String getDocumento() {
            return documento;
        }
        public String getNombreCompleto() {
            return nombreCompleto;
        }
        public void setNombreCompleto(String nombreCompleto) {
            if (nombreCompleto == null || nombreCompleto.trim().length()<3) {
                throw new IllegalArgumentException("Escriba el Nombre Completo del Responsable (Minimo 3 letras).");
            }
            this.nombreCompleto = nombreCompleto.trim();
        }
        public String getPais() {
            return pais;
        }
        public void setPais(String pais) {
            if (pais == null || pais.trim().isEmpty()) {
                throw new IllegalArgumentException("Escriba el Pais de origen del Responsable.");
            }
            this.pais = pais.trim();
        }
        @Override
        public String toString() {
            return nombreCompleto + "("+ documento +")";
        }

    }
