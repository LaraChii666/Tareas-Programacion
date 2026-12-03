import java.util.Scanner;

public class BarberiaProyecto {

    static Scanner scanner = new Scanner(System.in);

    static final double PRECIO_CORTE = 120.0;
    static final double PRECIO_BARBA = 100.0;
    static final double PRECIO_MASAJE = 150.0;
    static final double PRECIO_LIMPIEZA = 100.0;
    static final double PRECIO_COLORACION = 500.0;
    static final double PRECIO_PERMANENTE = 300.0;
    static final double PRECIO_PEINADO = 100.0;
    static final double PRECIO_CEJA = 150.0;

    static final int HORA_APERTURA = 9 * 60;
    static final int HORA_CIERRE = 18 * 60;
    static int[] duraciones = {30, 20, 60, 30, 90, 120, 30, 15};

    static final int MAX_CLIENTES = 100;
    static final int MAX_CITAS = 300;
    static final int ID_MASAJE = 2; //

    static int[] idClientes = new int[MAX_CLIENTES];
    static String[] nombres = new String[MAX_CLIENTES];
    static String[] telefonos = new String[MAX_CLIENTES];
    static int totalClientes = 0;

    static String[] barberos = {"Barbero 1", "Barbero 2", "Barbero 3", "Barbero 4"};
    static String[] masajista = {"Masajista"};

    static String[] servicios = {
            "Corte de cabello", "Arreglo de barba", "Masaje corporal", "Limpieza facial",
            "Coloración de cabello", "Permanentes", "Peinado", "Depilación de ceja"
    };
    static double[] precios = {
            PRECIO_CORTE, PRECIO_BARBA, PRECIO_MASAJE, PRECIO_LIMPIEZA,
            PRECIO_COLORACION, PRECIO_PERMANENTE, PRECIO_PEINADO, PRECIO_CEJA
    };

    static int[] idCitas = new int[MAX_CITAS];
    static int[] citaCliente = new int[MAX_CITAS];
    static int[] citaServicio = new int[MAX_CITAS];
    static int[] citaPersonal = new int[MAX_CITAS];
    static String[] citaFecha = new String[MAX_CITAS];
    static int[] citaInicio = new int[MAX_CITAS];
    static int[] citaFin = new int[MAX_CITAS];
    static String[] citaEstado = new String[MAX_CITAS];
    static int totalCitas = 0;

    public static void main(String[] args) {
        int opcion = 0;

        while (opcion != 10) {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1: registrarCliente(); break;
                case 2: consultarClientes(); break;
                case 3: registrarCita(); break;
                case 4: consultarAgenda(); break;
                case 5: mostrarPersonal(); break;
                case 6: mostrarServicios(); break;
                case 7: actualizarEstadoCita("Cancelada"); break;
                case 8: actualizarEstadoCita("Completada"); break;
                case 9: consultarIngresos(); break;
                case 10: System.out.println("\nGracias por elegir Barbería Yeezus. ¡Hasta pronto!"); break;
                default: System.out.println("Opción no válida.");
            }
        }
    }

    static void mostrarMenu() {
        System.out.println("\n==========================================");
        System.out.println("            BARBERÍA YEEZUS");
        System.out.println("==========================================");
        System.out.println("1. Registrar cliente");
        System.out.println("2. Consultar clientes");
        System.out.println("3. Registrar cita");
        System.out.println("4. Consultar agenda");
        System.out.println("5. Consultar personal");
        System.out.println("6. Consultar servicios");
        System.out.println("7. Cancelar cita");
        System.out.println("8. Completar cita");
        System.out.println("9. Consultar ingresos");
        System.out.println("10. Salir");
    }

    static int leerEntero(String mensaje) {
        System.out.print(mensaje);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    static int leerHora(String mensaje) {
        String[] partes = leerTexto(mensaje).split(":");
        if (partes.length != 2) {
            return -1;
        }
        try {
            int h = Integer.parseInt(partes[0].trim());
            int m = Integer.parseInt(partes[1].trim());
            if (h < 0 || h > 23 || m < 0 || m > 59) {
                return -1;
            }
            return h * 60 + m;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static String leerFecha(String mensaje) {
        String[] partes = leerTexto(mensaje).split("/");
        if (partes.length != 3) {
            return null;
        }
        try {
            int dia = Integer.parseInt(partes[0].trim());
            int mes = Integer.parseInt(partes[1].trim());
            int anio = Integer.parseInt(partes[2].trim());
            if (anio < 2024 || mes < 1 || mes > 12 || dia < 1 || dia > diasDelMes(mes, anio)) {
                return null;
            }
            return String.format("%02d/%02d/%04d", dia, mes, anio);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static int diasDelMes(int mes, int año) {
        switch (mes) {
            case 2:
                boolean bisiesto = (año % 4 == 0 && año % 100 != 0) || año % 400 == 0;
                return bisiesto ? 29 : 28;
            case 4: case 6: case 9: case 11:
                return 30;
            default:
                return 31;
        }
    }

    static String formatoHora(int minutos) {
        return String.format("%02d:%02d", minutos / 60, minutos % 60);
    }

    static void registrarCliente() {
        System.out.println("\n--- REGISTRAR CLIENTE ---");

        if (totalClientes >= MAX_CLIENTES) {
            System.out.println("No hay espacio para más registros.");
            return;
        }

        String nombre = leerTexto("Nombre: ");
        String telefono = leerTexto("Teléfono (10 dígitos): ");

        if (nombre.isEmpty()) {
            System.out.println("El nombre no puede estar vacío.");
            return;
        }
        if (!telefono.matches("\\d{10}")) {
            System.out.println("El teléfono debe tener exactamente 10 dígitos.");
            return;
        }
        if (buscarCliente(telefono) != -1) {
            System.out.println("El cliente ya está registrado.");
            return;
        }

        idClientes[totalClientes] = totalClientes + 1;
        nombres[totalClientes] = nombre;
        telefonos[totalClientes] = telefono;
        totalClientes++;

        System.out.println("Cliente registrado con ID " + totalClientes + ".");
    }

    static int buscarCliente(String telefono) {
        for (int i = 0; i < totalClientes; i++) {
            if (telefonos[i].equals(telefono)) {
                return i;
            }
        }
        return -1;
    }

    static void consultarClientes() {
        System.out.println("\n--- CLIENTES REGISTRADOS ---");
        if (totalClientes == 0) {
            System.out.println("Aún no hay clientes registrados.");
            return;
        }
        for (int i = 0; i < totalClientes; i++) {
            System.out.printf("ID %d | %s | Tel: %s%n", idClientes[i], nombres[i], telefonos[i]);
        }
    }

    static void mostrarPersonal() {
        System.out.println("\n--- PERSONAL ---");
        for (int i = 0; i < barberos.length; i++) {
            System.out.printf("%d. %s (barbero)%n", i + 1, barberos[i]);
        }
        System.out.println("   " + masajista[0] + " (masaje corporal)");
    }

    static void mostrarServicios() {
        System.out.println("\n--- SERVICIOS Y PRECIOS ---");
        for (int i = 0; i < servicios.length; i++) {
            System.out.printf("%d. %-22s $%.2f MXN%n", i + 1, servicios[i], precios[i]);
        }
    }

    static String nombrePersonal(int pos) {
        if (pos < barberos.length) {
            return barberos[pos];
        }
        return masajista[pos - barberos.length];
    }

    static void registrarCita() {
        System.out.println("\n--- REGISTRAR CITA ---");

        if (totalCitas >= MAX_CITAS) {
            System.out.println("No hay espacio para más citas.");
            return;
        }

        String telefono = leerTexto("Teléfono del cliente: ");
        int cliente = buscarCliente(telefono);
        if (cliente == -1) {
            System.out.println("Primero debe registrarse el cliente.");
            return;
        }
        System.out.println("Cliente: " + nombres[cliente]);

        mostrarServicios();
        int servicio = leerEntero("Servicio: ") - 1;
        if (servicio < 0 || servicio >= servicios.length) {
            System.out.println("Servicio inválido. Operación cancelada.");
            return;
        }

        int personal;
        if (servicio == ID_MASAJE) {
            personal = barberos.length;
            System.out.println("Este servicio lo atiende: " + masajista[0]);
        } else {
            System.out.println("\nBarberos disponibles:");
            for (int i = 0; i < barberos.length; i++) {
                System.out.printf("%d. %s%n", i + 1, barberos[i]);
            }
            personal = leerEntero("Barbero: ") - 1;
            if (personal < 0 || personal >= barberos.length) {
                System.out.println("Barbero inválido. Operación cancelada.");
                return;
            }
        }

        String fecha = leerFecha("Fecha (dd/mm/aaaa): ");
        if (fecha == null) {
            System.out.println("Fecha inválida. Operación cancelada.");
            return;
        }
        int inicio = leerHora("Hora de inicio (HH:mm): ");
        if (inicio == -1) {
            System.out.println("Hora inválida. Operación cancelada.");
            return;
        }

        int fin = inicio + duraciones[servicio];

        if (inicio < HORA_APERTURA || fin > HORA_CIERRE) {
            System.out.println("Cita rechazada: el servicio debe quedar entre las "
                    + formatoHora(HORA_APERTURA) + " y las " + formatoHora(HORA_CIERRE) + ".");
            return;
        }

        if (!personalDisponible(personal, fecha, inicio, fin)) {
            System.out.println("Cita rechazada: " + nombrePersonal(personal)
                    + " ya tiene una cita en ese horario.");
            return;
        }

        idCitas[totalCitas] = totalCitas + 1;
        citaCliente[totalCitas] = cliente;
        citaServicio[totalCitas] = servicio;
        citaPersonal[totalCitas] = personal;
        citaFecha[totalCitas] = fecha;
        citaInicio[totalCitas] = inicio;
        citaFin[totalCitas] = fin;
        citaEstado[totalCitas] = "Pendiente";
        totalCitas++;

        mostrarComprobante(totalCitas - 1);
    }

    static boolean personalDisponible(int personal, String fecha, int inicio, int fin) {
        for (int i = 0; i < totalCitas; i++) {
            if (citaPersonal[i] == personal
                    && citaFecha[i].equals(fecha)
                    && !citaEstado[i].equals("Cancelada")) {
                if (inicio < citaFin[i] && fin > citaInicio[i]) {
                    return false;
                }
            }
        }
        return true;
    }

    static void mostrarComprobante(int c) {
        System.out.println("\n===== CITA REGISTRADA =====");
        System.out.println("Cita No.: " + idCitas[c]);
        System.out.println("Cliente:  " + nombres[citaCliente[c]]);
        System.out.println("Servicio: " + servicios[citaServicio[c]]);
        System.out.println("Personal: " + nombrePersonal(citaPersonal[c]));
        System.out.println("Fecha:    " + citaFecha[c]);
        System.out.println("Horario:  " + formatoHora(citaInicio[c]) + " - " + formatoHora(citaFin[c]));
        System.out.printf("Precio:   $%.2f MXN%n", precios[citaServicio[c]]);
        System.out.println("Estado:   " + citaEstado[c]);
        System.out.println("===========================");
    }

    static void consultarAgenda() {
        System.out.println("\n--- AGENDA ---");
        if (totalCitas == 0) {
            System.out.println("Aún no hay citas registradas.");
            return;
        }
        for (int i = 0; i < totalCitas; i++) {
            System.out.printf("#%d | %s %s-%s | %s | %s | %s | %s%n",
                    idCitas[i], citaFecha[i],
                    formatoHora(citaInicio[i]), formatoHora(citaFin[i]),
                    nombres[citaCliente[i]], servicios[citaServicio[i]],
                    nombrePersonal(citaPersonal[i]), citaEstado[i]);
        }
    }

    static void actualizarEstadoCita(String nuevoEstado) {
        String accion = nuevoEstado.equals("Cancelada") ? "CANCELAR" : "COMPLETAR";
        System.out.println("\n--- " + accion + " CITA ---");

        int id = leerEntero("Identificador de la cita: ");
        int pos = -1;
        for (int i = 0; i < totalCitas; i++) {
            if (idCitas[i] == id) {
                pos = i;
                break;
            }
        }

        if (pos == -1) {
            System.out.println("Cita no encontrada.");
            return;
        }
        if (!citaEstado[pos].equals("Pendiente")) {
            System.out.println("Solo se pueden modificar citas pendientes (estado actual: "
                    + citaEstado[pos] + ").");
            return;
        }

        citaEstado[pos] = nuevoEstado;
        System.out.println("La cita #" + id + " ahora está " + nuevoEstado + ".");
    }

    static void consultarIngresos() {
        System.out.println("\n--- INGRESOS ---");
        double total = 0;
        int completadas = 0;

        for (int i = 0; i < totalCitas; i++) {
            if (citaEstado[i].equals("Completada")) {
                total += precios[citaServicio[i]];
                completadas++;
            }
        }

        System.out.println("Servicios completados: " + completadas);
        System.out.printf("Ingresos acumulados: $%.2f MXN%n", total);
    }
}
