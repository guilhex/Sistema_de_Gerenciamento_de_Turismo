package br.edu.turismo.model;

public record Reservation(int id, int userId, String name, String contact,
                          int adults, int children, PackageType packageType, boolean confirmed) {
    public enum PackageType {
        FULL("Todo o percurso"), HALF("Meio percurso");

        private final String description;
        PackageType(String description) { this.description = description; }
        public String description() { return description; }

        public static PackageType fromCode(int code) {
            return switch (code) {
                case 1 -> FULL;
                case 2 -> HALF;
                default -> throw new IllegalArgumentException("Escolha um pacote válido (1 ou 2).");
            };
        }
    }
}
