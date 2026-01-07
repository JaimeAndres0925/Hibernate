package org.example;

import Entidades.Ejemplar;
import Entidades.Usuario;
import Entidades.Libro;
import Entidades.Prestamo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Scanner;

public class App {

    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("biblioteca");
    private static final Scanner teclado = new Scanner(System.in);
    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        while (true) {
            System.out.println("\n======= MENU DE BIBLIOTECA =======");
            System.out.println("1. Gestionar o Modificar Ejemplares");
            System.out.println("2. Gestionar o Modificar Usuarios");
            System.out.println("3. Gestionar o Modificar Libros");
            System.out.println("4. Gestionar o Modificar Prestamos");
            System.out.println("5. Salir");
            System.out.print("Opción: ");
            int opcion = teclado.nextInt();
            switch (opcion) {
                case 1 -> menuEjemplares();
                case 2 -> menuUsuarios();
                case 3 -> menuLibros();
                case 4 -> menuPrestamos();
                case 5 -> {
                    emf.close();
                    return;
                }
                default -> System.out.println("Opción no válida.");
            }
        }
    }


             // ============================
             //      MENÚ EJEMPLARES
             // ============================


    private static void menuEjemplares() {
        System.out.println("\n--- Gestión de Ejemplares ---");
        System.out.println("1. Listar ejemplares");
        System.out.println("2. Crear ejemplar");
        System.out.println("3. Cambiar estado");
        System.out.println("4. Eliminar ejemplar");
        System.out.print("Opción: ");

        int opcion = teclado.nextInt();

        switch (opcion) {
            case 1 -> listarEjemplares();
            case 2 -> crearEjemplar();
            case 3 -> cambiarEstadoEjemplar();
            case 4 -> eliminarEjemplar();
            default -> System.out.println("Opción no válida.");
        }
    }

    private static void listarEjemplares() {
        EntityManager em = emf.createEntityManager();
        List<Ejemplar> listaEjemplares = em.createQuery("FROM Ejemplar", Ejemplar.class).getResultList();
        listaEjemplares.forEach(System.out::println);
        em.close();
    }

    private static void crearEjemplar() {

        System.out.print("Introduce el ISBN del libro: ");
        String isbn = teclado.nextLine().trim();

        System.out.print("Introduce el estado (Disponible/Prestado/Dañado): ");
        String estado = teclado.nextLine();

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        // 1. Buscar libro ANTES de persistir nada
        Libro libro = buscarLibroPorIsbn(em, isbn);

        if (libro == null) {
            System.out.println("No existe un libro con ese ISBN.");
            em.getTransaction().rollback();
            em.close();
            return;
        }

        // 2. Crear ejemplar
        Ejemplar ejemplar = new Ejemplar();
        ejemplar.setLibro(libro);
        ejemplar.setEstado(estado);

        em.persist(ejemplar);

        em.getTransaction().commit();
        em.close();

        System.out.println("Ejemplar creado correctamente.");
    }

    private static void cambiarEstadoEjemplar() {
        System.out.print("Introduce el ID del ejemplar: ");
        int id = teclado.nextInt();
        teclado.nextLine();

        System.out.print("Introduce el nuevo estado: (Disponible/Prestado/Dañado): ");
        String estado = teclado.nextLine();

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Ejemplar ejemplar = buscarEjemplarPorId(em, id);
        // Cambiamos el estado del ejemplar
        if (ejemplar != null) {
            ejemplar.setEstado(estado);
            em.getTransaction().commit();
            System.out.println("Estado del ejemplar " + id + " actualizado.");
        } else {
            System.out.println("Ejemplar no encontrado.");
            em.getTransaction().rollback();
        }
        em.close();
    }

    private static void eliminarEjemplar() {
        System.out.print("Introduce ID del ejemplar: ");
        int id = teclado.nextInt();

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Ejemplar ejemplar = buscarEjemplarPorId(em, id);

        //Eliminamos el ejemplar
        if (ejemplar != null) {
            em.remove(ejemplar);
            em.getTransaction().commit();
            System.out.println("Ejemplar " + id + " eliminado.");
        } else {
            System.out.println("Ejemplar no encontrado.");
            em.getTransaction().rollback();
        }

        em.close();
    }
    // Metodo para buscar ejemplares
    private static Ejemplar buscarEjemplarPorId(EntityManager em, int id) {
        List<Ejemplar> listaEjemplar = em.createQuery(
                "SELECT e FROM Ejemplar e WHERE e.id = :id", Ejemplar.class)
                .setParameter("id", id)
                .getResultList();

        return listaEjemplar.isEmpty() ? null : listaEjemplar.get(0);
    }


                 // ============================ //
                 //         MENÚ USUARIOS        //
                 // ============================ //


    private static void menuUsuarios() {

        System.out.println("\n--- Gestión de Usuarios ---");
        System.out.println("1. Listar usuarios");
        System.out.println("2. Crear usuario");
        System.out.println("3. Eliminar usuario");
        System.out.print("Opción: ");

        int opcion = teclado.nextInt();

        switch (opcion) {
            case 1 -> listarUsuarios();
            case 2 -> crearUsuario();
            case 3 -> eliminarUsuario();
            default -> System.out.println("Opción no válida.");
        }
    }

    private static void listarUsuarios() {
        EntityManager em = emf.createEntityManager();
        List<Usuario> listaUsuarios = em.createQuery("FROM Usuario", Usuario.class).getResultList();
        listaUsuarios.forEach(System.out::println);
        em.close();
    }

    private static void crearUsuario() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Introduce el DNI del usuario: ");
        String dni = sc.nextLine();

        System.out.print("Introduce el nombre del usuario: ");
        String nombre = sc.nextLine();

        System.out.print("Introduce el email del usuario: ");
        String email = sc.nextLine();

        System.out.print("Introduce la contraseña del usuario: ");
        String pass = sc.nextLine();

        System.out.print("Introduce el tipo de usuario (normal/administrador): ");
        String tipo = sc.nextLine();

        Usuario usuario = new Usuario();
        usuario.setDni(dni);
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(pass);
        usuario.setTipo(tipo);

        // Creamos el usuario
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.persist(usuario);
        em.getTransaction().commit();
        em.close();

        System.out.println("Usuario creado.");
    }

    private static void eliminarUsuario() {
        System.out.print("ID del usuario: ");
        int id = teclado.nextInt();

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        // Eliminamos el usuario
        Usuario u = buscarUsuarioPorId(em, id);
        if (u != null) {
            em.remove(u);
            em.getTransaction().commit();
            System.out.println("Usuario " + id + " eliminado.");
        } else {
            System.out.println("Usuario no encontrado.");
            em.getTransaction().rollback();
        }

        em.close();
    }
    // Metodo para buscar usuarios
    private static Usuario buscarUsuarioPorId(EntityManager em, int id) {
        List<Usuario> lista = em.createQuery(
                "SELECT u FROM Usuario u WHERE u.id = :id", Usuario.class)
                .setParameter("id", id)
                .getResultList();

        return lista.isEmpty() ? null : lista.get(0);
    }


               // ============================ //
               //          MENÚ LIBROS         //
               // ============================ //


    private static void menuLibros() {
        System.out.println("\n--- Gestión de Libros ---");
        System.out.println("1. Listar libros");
        System.out.println("2. Crear libro");
        System.out.println("3. Eliminar libro");
        System.out.print("Opción: ");

        int opcion = teclado.nextInt();

        switch (opcion) {
            case 1 -> listarLibros();
            case 2 -> crearLibro();
            case 3 -> eliminarLibro();
            default -> System.out.println("Opción no válida.");
        }
    }
    private static void listarLibros() {
        EntityManager em = emf.createEntityManager();
        List<Libro> lista = em.createQuery("FROM Libro", Libro.class).getResultList();
        lista.forEach(System.out::println);
        em.close();
    }

    private static void crearLibro() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Introduce el ISBN del libro: ");
        String isbn = sc.nextLine().trim();

        System.out.print("Introduce el nombre del libro: ");
        String nombre = sc.nextLine();

        System.out.print("Introduce el autor del libro: ");
        String autor = sc.nextLine();

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        // 1. Persistir el libro primero
        Libro libro = new Libro(isbn, nombre, autor);
        em.persist(libro);

        // 2. Crear ejemplar inicial
        Ejemplar ejemplar = new Ejemplar();
        ejemplar.setLibro(libro);
        ejemplar.setEstado("Disponible");

        em.persist(ejemplar);

        em.getTransaction().commit();
        em.close();

        System.out.println("Libro y ejemplar inicial creados correctamente.");
    }

    private static void eliminarLibro() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Introduce el ISBN del libro: ");
        String isbn = sc.nextLine();

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Libro libro = buscarLibroPorIsbn(em, isbn);
        // Eliminamos el libro
        if (libro != null) {
            em.remove(libro);
            em.getTransaction().commit();
            System.out.println("Libro " + isbn + " eliminado.");
        } else {
            System.out.println("Libro no encontrado.");
            em.getTransaction().rollback();
        }

        em.close();
    }

    //Metodo para buscar libros
    private static Libro buscarLibroPorIsbn(EntityManager em, String isbn) {
        List<Libro> listaLibros = em.createQuery(
                        "SELECT l FROM Libro l WHERE l.isbn = :isbn", Libro.class)
                .setParameter("isbn", isbn)
                .getResultList();

        return listaLibros.isEmpty() ? null : listaLibros.get(0);
    }


                // ============================ //
                //        MENÚ PRÉSTAMOS        //
                // ============================ //


    private static void menuPrestamos() {
        System.out.println("\n--- Gestión de Préstamos ---");
        System.out.println("1. Listar préstamos");
        System.out.println("2. Crear préstamo");
        System.out.println("3. Registrar devolución");
        System.out.print("Opción: ");

        int opcion = teclado.nextInt();

        switch (opcion) {
            case 1 -> listarPrestamos();
            case 2 -> crearPrestamo();
            case 3 -> devolverPrestamo();
            default -> System.out.println("Opción no válida.");
        }
    }

    private static void listarPrestamos() {
        EntityManager em = emf.createEntityManager();
        List<Prestamo> lista = em.createQuery("FROM Prestamo", Prestamo.class).getResultList();
        lista.forEach(System.out::println);
        em.close();
    }

    private static void crearPrestamo() {
        Scanner sc = new Scanner(System.in);

        System.out.print("Introduce ID del usuario: ");
        int idUsuario = sc.nextInt();

        System.out.print("Introduce ID del ejemplar: ");
        int idEjemplar = sc.nextInt();

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Usuario usuario = buscarUsuarioPorId(em, idUsuario);
        Ejemplar ejemplar = buscarEjemplarPorId(em, idEjemplar);

        // Si no encontramos el usuario o el ejemplar volvemos porque no podemos
        // crear el prestamo
        if (usuario == null || ejemplar == null) {
            System.out.println("Usuario o ejemplar no encontrado.");
            em.getTransaction().rollback();
            em.close();
            return;
        }

        // VALIDACIÓN 1: Usuario penalizado
        if (usuarioPenalizado(usuario)) {
            System.out.println("El usuario está penalizado hasta: " + usuario.getPenalizacionHasta());
            em.getTransaction().rollback();
            em.close();
            return;
        }

        // VALIDACIÓN 2: Máximo 3 préstamos activos
        long activos = em.createQuery("SELECT COUNT(p) FROM Prestamo p WHERE p.usuario.id = :id AND p.fechaDevolucion IS NULL",
                Long.class
        ).setParameter("id", idUsuario).getSingleResult();

        if (activos >= 3) {
            System.out.println("El usuario ya tiene 3 préstamos activos.");
            em.getTransaction().rollback();
            em.close();
            return;
        }

        // VALIDACIÓN 3: el ejemplar está disponible
        if (!ejemplar.getEstado().equalsIgnoreCase("Disponible")) {
            System.out.println("El ejemplar no está disponible.");
            em.getTransaction().rollback();
            em.close();
            return;
        }

        // Creamos el préstamo
        Prestamo p = new Prestamo();
        p.setUsuario(usuario);
        p.setEjemplar(ejemplar);
        p.setFechaInicio(LocalDate.now());

        ejemplar.setEstado("Prestado");

        em.persist(p);
        em.getTransaction().commit();
        em.close();

        System.out.println("Préstamo creado correctamente.");
    }

    private static void devolverPrestamo() {

        System.out.print("introduce el ID del préstamo: ");
        int id = teclado.nextInt();

        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();

        Prestamo prestamo = buscarPrestamoPorId(em, id);

        //Eliminamos el prestamo
        if (prestamo == null) {
            System.out.println("Préstamo no encontrado.");
            em.getTransaction().rollback();
            em.close();
            return;
        }

        LocalDate hoy = LocalDate.now();
        prestamo.setFechaDevolucion(hoy);

        // Calcular retraso
        LocalDate fechaLimite = prestamo.getFechaInicio().plusDays(15);
        int diasRetraso = (int) ChronoUnit.DAYS.between(fechaLimite, hoy);

        if (diasRetraso > 0) {
            System.out.println("Retraso de " + diasRetraso + " días. Aplicando penalización...");
            aplicarPenalizacion(prestamo.getUsuario(), diasRetraso);
        }

        // Devolvemos el ejemplar
        prestamo.getEjemplar().setEstado("Disponible");

        em.getTransaction().commit();
        em.close();

        System.out.println("Devolución registrada.");
    }

    // Metodos de ayuda
    private static Prestamo buscarPrestamoPorId(EntityManager em, int id) {
        List<Prestamo> listaPrestamos = em.createQuery(
                "SELECT p FROM Prestamo p WHERE p.id = :id", Prestamo.class)
                .setParameter("id", id)
                .getResultList();

        return listaPrestamos.isEmpty() ? null : listaPrestamos.get(0);
    }

    private static boolean usuarioPenalizado(Usuario usuario) {
        //Devolvemos true or false en funcion de sí se ha entregado a tiempo el libro o no
        LocalDate hoy = LocalDate.now();
        return usuario.getPenalizacionHasta() != null && usuario.getPenalizacionHasta().isAfter(hoy);
    }

    private static void aplicarPenalizacion(Usuario usuario, int diasRetraso) {
        // Cálculo para saber los días de penalización que tenemos que aplicar
        int bloques = (int) Math.ceil(diasRetraso / 15.0);
        int diasPenalizacion = bloques * 15;

        LocalDate nuevaFecha = LocalDate.now().plusDays(diasPenalizacion);

        // Si ya estaba penalizado, extendemos la penalización
        if (usuario.getPenalizacionHasta() != null && usuario.getPenalizacionHasta().isAfter(LocalDate.now())) {
            nuevaFecha = usuario.getPenalizacionHasta().plusDays(diasPenalizacion);
        }

        usuario.setPenalizacionHasta(nuevaFecha);
    }


}