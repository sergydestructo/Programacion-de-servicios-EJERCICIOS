package ejercicionotasmediaspsp;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class Servidor {

    private ServerSocket serverSocket;
    private final GestorNotas gestorNotas = new GestorNotas();

    final String COMANDO_TERMINACION = "salir()";

    public void ejecutarConexion(int puerto) {

        try {
            serverSocket = new ServerSocket(puerto);

            mostrarTexto("Servidor iniciado en el puerto " + puerto + "\n");

            while (true) {

                Socket socket = serverSocket.accept();

                mostrarTexto("Cliente conectado: "
                        + socket.getInetAddress().getHostName() + "\n");

                GestorCliente cliente = new GestorCliente(socket);

                Thread hilo = new Thread(cliente);

                hilo.start();
            }

        } catch (IOException e) {
            mostrarTexto("Error en el servidor: " + e.getMessage());
        }
    }

    private class GestorCliente implements Runnable {

        private final Socket socket;
        private DataInputStream bufferDeEntrada;
        private DataOutputStream bufferDeSalida;

        public GestorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {

            try {

                bufferDeEntrada = new DataInputStream(
                        socket.getInputStream());

                bufferDeSalida = new DataOutputStream(
                        socket.getOutputStream());

                bufferDeSalida.flush();

                recibirDatos();

            } catch (IOException e) {

                mostrarTexto("Error con el cliente: " + e.getMessage());

            } finally {

                cerrarConexion();
            }
        }

        public void recibirDatos() throws IOException {

            String st;

            do {

                st = bufferDeEntrada.readUTF();

                mostrarTexto("[Cliente "
                        + socket.getInetAddress().getHostAddress()
                        + "] => " + st + "\n");

                if (st.equals(COMANDO_TERMINACION)) {
                    break;
                }

                enviar(gestionOpciones(st));
                enviar("MENU");

            } while (true);
        }

        public void enviar(String mensaje) {

            try {

                bufferDeSalida.writeUTF(mensaje);
                bufferDeSalida.flush();

            } catch (IOException e) {

                mostrarTexto("Error al enviar: " + e.getMessage());
            }
        }

        public String gestionOpciones(String opcion)
                throws IOException {

            switch (opcion) {

                case "1" -> {
                    synchronized (gestorNotas) {
                        return gestorNotas.mostrarNotaMedia();
                    }
                }

                case "2" -> {
                    synchronized (gestorNotas) {
                        return gestorNotas.mostrarNotas();
                    }
                }

                case "3" -> {

                    enviar("Introduce el nombre del alumno: ");

                    String alumno = bufferDeEntrada.readUTF();

                    synchronized (gestorNotas) {
                        return gestorNotas.mostrarNotaAlumno(alumno);
                    }
                }

                case "4" -> {

                    enviar("Introduce el nombre del alumno:");

                    String nombre = bufferDeEntrada.readUTF();

                    enviar("Introduce la nota:");

                    String notaTexto = bufferDeEntrada.readUTF();

                    try {

                        double nota = Double.parseDouble(notaTexto);

                        synchronized (gestorNotas) {
                            return gestorNotas.guardarAlumno(nombre, nota);
                        }

                    } catch (NumberFormatException e) {

                        return "La nota introducida no es válida";
                    }
                }

                default -> {
                    return "Esa opción no es válida";
                }
            }
        }

        public void cerrarConexion() {

            try {

                if (bufferDeEntrada != null) {
                    bufferDeEntrada.close();
                }

                if (bufferDeSalida != null) {
                    bufferDeSalida.close();
                }

                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }

                mostrarTexto("Cliente desconectado\n");

            } catch (IOException e) {

                mostrarTexto("Error al cerrar conexión: "
                        + e.getMessage());
            }
        }
    }

    public static void mostrarTexto(String texto) {
        System.out.print(texto);
    }

    public static void main(String[] args) {

        Servidor servidor = new Servidor();

        Scanner sc = new Scanner(System.in);

        mostrarTexto("Ingresa el puerto [5050 por defecto]: ");

        String puerto = sc.nextLine();

        if (puerto.isEmpty()) {
            puerto = "5050";
        }

        servidor.ejecutarConexion(Integer.parseInt(puerto));
    }
}
