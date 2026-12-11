package br.edu.turismo.cli;

import br.edu.turismo.model.Reservation;
import br.edu.turismo.model.User;
import br.edu.turismo.service.TourismService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Scanner;

public final class ConsoleApp {
    private final Scanner input;
    private final TourismService service;
    private final String adminPassword;

    public ConsoleApp(Scanner input, TourismService service, String adminPassword) {
        this.input = input;
        this.service = service;
        this.adminPassword = adminPassword;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Cavernas do Peruaçu ===\n1 - Usuário\n2 - Administrador\n3 - Encerrar");
            switch (readInt("Opção: ")) {
                case 1 -> userEntry();
                case 2 -> adminEntry();
                case 3 -> { running = false; System.out.println("Até logo!"); }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void userEntry() {
        while (true) {
            System.out.println("\n1 - Cadastrar\n2 - Fazer login\n3 - Voltar");
            int option = readInt("Opção: ");
            if (option == 3) return;
            try {
                if (option == 1) {
                    User user = service.register(readLine("E-mail: "), readSecret("Senha (mínimo 8 caracteres): "));
                    System.out.println("Cadastro concluído. Seu ID é " + user.id() + ".");
                } else if (option == 2) {
                    var user = service.login(readLine("E-mail: "), readSecret("Senha: "));
                    if (user.isPresent()) userMenu(user.get());
                    else System.out.println("E-mail ou senha incorretos.");
                } else System.out.println("Opção inválida.");
            } catch (IOException | IllegalArgumentException exception) { showError(exception); }
        }
    }

    private void userMenu(User user) {
        while (true) {
            System.out.println("\n=== Área do usuário: " + user.email() + " ===\n1 - Informações do parque\n2 - Fazer reserva\n3 - Ver minhas reservas\n4 - Cancelar reserva\n5 - Voltar");
            switch (readInt("Opção: ")) {
                case 1 -> showParkInfo();
                case 2 -> createReservation(user.id());
                case 3 -> listReservations(user.id());
                case 4 -> cancelReservation(user.id());
                case 5 -> { return; }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void createReservation(int userId) {
        try {
            String name = readLine("Nome do responsável: ");
            String contact = readLine("Contato: ");
            int adults = readInt("Quantidade de adultos: ");
            int children = readInt("Quantidade de crianças: ");
            System.out.println("1 - Todo o percurso\n2 - Meio percurso");
            Reservation reservation = service.createReservation(userId, name, contact, adults, children, readInt("Pacote: "));
            System.out.println("Reserva " + reservation.id() + " criada. Aguardando confirmação.");
        } catch (IOException | IllegalArgumentException exception) { showError(exception); }
    }

    private void listReservations(int userId) {
        try { printReservations(service.reservationsFor(userId)); }
        catch (IOException exception) { showError(exception); }
    }

    private void cancelReservation(int userId) {
        try {
            service.cancelReservation(userId, readInt("ID da reserva: "));
            System.out.println("Reserva cancelada.");
        } catch (IOException | IllegalArgumentException exception) { showError(exception); }
    }

    private void adminEntry() {
        if (adminPassword == null || adminPassword.isBlank()) {
            System.out.println("Acesso administrativo desativado. Configure TURISMO_ADMIN_PASSWORD.");
            return;
        }
        if (!MessageDigest.isEqual(adminPassword.getBytes(StandardCharsets.UTF_8),
                readSecret("Senha do administrador: ").getBytes(StandardCharsets.UTF_8))) {
            System.out.println("Senha incorreta.");
            return;
        }
        adminMenu();
    }

    private void adminMenu() {
        while (true) {
            System.out.println("\n=== Administração ===\n1 - Criar reserva para usuário\n2 - Listar todas as reservas\n3 - Confirmar reserva\n4 - Voltar");
            switch (readInt("Opção: ")) {
                case 1 -> {
                    try {
                        int userId = readInt("ID do usuário: ");
                        String name = readLine("Nome do responsável: ");
                        String contact = readLine("Contato: ");
                        int adults = readInt("Quantidade de adultos: ");
                        int children = readInt("Quantidade de crianças: ");
                        System.out.println("1 - Todo o percurso\n2 - Meio percurso");
                        Reservation reservation = service.createReservation(userId, name, contact, adults, children, readInt("Pacote: "));
                        System.out.println("Reserva " + reservation.id() + " criada.");
                    } catch (IOException | IllegalArgumentException exception) { showError(exception); }
                }
                case 2 -> {
                    try { printReservations(service.allReservations()); }
                    catch (IOException exception) { showError(exception); }
                }
                case 3 -> {
                    try {
                        Reservation reservation = service.confirmReservation(readInt("ID da reserva: "));
                        System.out.println("Reserva " + reservation.id() + " confirmada.");
                    } catch (IOException | IllegalArgumentException exception) { showError(exception); }
                }
                case 4 -> { return; }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void printReservations(List<Reservation> reservations) {
        if (reservations.isEmpty()) { System.out.println("Nenhuma reserva encontrada."); return; }
        for (Reservation reservation : reservations) {
            System.out.printf("Reserva %d | Usuário %d | %s | %s | adultos: %d | crianças: %d | %s%n",
                    reservation.id(), reservation.userId(), reservation.name(), reservation.packageType().description(),
                    reservation.adults(), reservation.children(), reservation.confirmed() ? "Confirmada" : "Aguardando confirmação");
        }
    }

    private void showParkInfo() {
        System.out.println("\nParque Nacional Cavernas do Peruaçu — unidade de conservação criada em 21 de setembro de 1999.");
        System.out.println("Endereço: Rodovia MG-135, km 155, s/n, Januária - MG.");
        System.out.println("Telefone: (38) 3623-1038 / 3623-1039");
        System.out.println("E-mail para informações e agendamento: cavernas.peruacu@icmbio.gov.br");
        System.out.println("Administração: Instituto Chico Mendes de Conservação da Biodiversidade (ICMBio).");
        System.out.println("Confirme horários, regras de visitação e contatos nos canais oficiais antes de viajar.");
    }

    private int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try { return Integer.parseInt(value); }
            catch (NumberFormatException exception) { System.out.println("Digite um número inteiro válido."); }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private String readSecret(String prompt) {
        System.out.print(prompt);
        return input.nextLine();
    }

    private static void showError(Exception exception) {
        String message = exception.getMessage();
        System.out.println(message == null || message.isBlank() ? "Não foi possível concluir a operação." : message);
    }
}
