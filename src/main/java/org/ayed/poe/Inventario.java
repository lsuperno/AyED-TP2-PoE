package org.ayed.poe;

import org.ayed.tda.matriz.Matriz;
import org.ayed.tda.vector.VectorDinamico;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Inventario {
    private final int ancho;
    private final int alto;
    private final Matriz<Item> inventario;

    private record Coordenada(int x, int y) {
    }

    /**
     * Constructor del Inventario.
     * <p>
     * Crea una grilla de inventario vacía con las dimensiones especificadas.
     *
     * @param ancho El ancho de la grilla del inventario.
     * @param alto  La altura de la grilla del inventario.
     * @throws IllegalArgumentException si el ancho o la altura son menores a 1.
     */
    public Inventario(int ancho, int alto) {
        this.ancho = ancho;
        this.alto = alto;
        this.inventario = new Matriz<>(ancho, alto, null);
    }


    public int getAncho() {
        return ancho;
    }


    public int getAlto() {
        return alto;
    }

    /**
     * Valída si una coordenada está dentro de los límites del inventario.
     *
     * @param x La coordenada x.
     * @param y La coordenada y.
     * @throws InventarioFueraDeLimitesException si la coordenada está fuera de los límites.
     */
    private void validarCoordenada(int x, int y) {
        if (x < 0 || x >= ancho || y < 0 || y >= alto) {
            throw new InventarioFueraDeLimitesException("La coordenada (" + x + "," + y + ") está fuera de los límites del inventario");
        }
    }

    /**
     * Obtiene el item en una coordenada específica.
     *
     * @param x La coordenada x.
     * @param y La coordenada y.
     * @return El Item en la coordenada especificada, o null si la celda está vacía.
     * @throws InventarioFueraDeLimitesException Si x o y están fuera de las dimensiones de la grilla.
     */
    public Item obtenerItem(int x, int y) {
        validarCoordenada(x, y);
        return inventario.elemento(x, y);
    }

    /**
     * Verifica si ya existe un item con el mismo ID en el inventario.
     *
     * @param item El item a verificar.
     * @throws ItemDuplicadoException si ya existe un item con el mismo ID.
     */
    private void verificarDuplicado(Item item) {
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                Item existente = inventario.elemento(x, y);
                if (existente != null && existente.getId() == item.getId()) {
                    throw new ItemDuplicadoException("Ya existe un item con el ID " + item.getId());
                }
            }
        }
    }

    /**
     * Coloca un item en una coordenada específica (x, y).
     * <p>
     * <b>Éxito:</b> El item es colocado. {@link #obtenerItem(int, int)} para cada coordenada dentro del
     * área del item devuelve el item colocado.
     *
     * @param x    La coordenada x de la esquina superior izquierda.
     * @param y    La coordenada y de la esquina superior izquierda.
     * @param item El item a colocar.
     * @throws InventarioFueraDeLimitesException Si el área del item cae parcial o totalmente fuera de la grilla.
     * @throws EspacioOcupadoException           Si una o más coordenadas requeridas por el área ya están ocupadas.
     * @throws ItemDuplicadoException            Si un item con el mismo ID ya existe en el inventario.
     */
    public void colocarItem(int x, int y, Item item) {
        int x2 = x + item.getAncho() - 1;
        int y2 = y + item.getAlto() - 1;
        validarCoordenada(x, y);
        validarCoordenada(x2, y2);

        verificarDuplicado(item);

        for (int i = x; i <= x2; i++) {
            for (int j = y; j <= y2; j++) {

                if (inventario.elemento(i, j) != null) {
                    throw new EspacioOcupadoException("La posición (" + i + "," + j + ") ya está ocupada");
                }
            }
        }

        for (int i = x; i <= x2; i++) {
            for (int j = y; j <= y2; j++) {
                inventario.asignar(i, j, item);
            }
        }
    }


    /**
     * Verifica si el área requerida por un item está libre en una posición específica.
     *
     * @param x    La coordenada x de la esquina superior izquierda.
     * @param y    La coordenada y de la esquina superior izquierda.
     * @param item El item para el cual verificar el espacio.
     * @return true si el espacio está libre, false en caso contrario.
     */
    private boolean espacioLibre(int x, int y, Item item) {
        for (int i = x; i < x + item.getAncho(); i++) {
            for (int j = y; j < y + item.getAlto(); j++) {
                if (inventario.elemento(i, j) != null) return false;
            }
        }
        return true;
    }

    /**
     * Coloca automáticamente un item en el primer espacio disponible.
     * <p>
     * Escanea el inventario de izquierda a derecha y de arriba hacia abajo para encontrar el primer
     * bloque contiguo de celdas vacías para el item.
     * <p>
     * <b>Éxito:</b> El item es colocado en el primer espacio lógicamente disponible.
     *
     * @param item El item a colocar automáticamente.
     * @throws InventarioLlenoException Si el inventario no tiene un bloque contiguo de celdas vacías lo suficientemente grande.
     * @throws ItemDuplicadoException   Si un item con el mismo ID ya existe en el inventario.
     */
    public void colocarItem(Item item) {
        verificarDuplicado(item);

        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                if (x + item.getAncho() <= ancho && y + item.getAlto() <= alto) {
                    if (espacioLibre(x, y, item)) {
                        colocarItem(x, y, item);
                        return;
                    }
                }
            }
        }

        throw new InventarioLlenoException("No hay espacio disponible en el inventario");
    }

    /**
     * Elimina un item por su ID.
     * <p>
     * <b>Éxito:</b> Elimina el item con el ID correspondiente. {@link #obtenerItem(int, int)} para todas las coordenadas que
     * el item ocupaba ahora devuelve null.
     *
     * @param id El ID del item a eliminar.
     * @return El Item eliminado.
     * @throws ItemNoEncontradoException Si no existe ningún item con el ID dado.
     */
    public Item eliminarItem(int id) {
        Coordenada ancla = encontrarAnclaItem(id);
        if (ancla == null) {
            throw new ItemNoEncontradoException("No se encontró el item con el ID " + id);
        }
        return borrarItemDesdeAncla(ancla.x, ancla.y);
    }

    /**
     * Elimina el item que ocupa una coordenada específica.
     * <p>
     * <b>Éxito:</b> Elimina el item que ocupa (x, y). {@link #obtenerItem(int, int)} para todas las coordenadas que
     * el item ocupaba ahora devuelve null.
     *
     * @param x La coordenada x.
     * @param y La coordenada y.
     * @return El Item eliminado.
     * @throws ItemNoEncontradoException         Si la coordenada (x, y) está actualmente vacía (null).
     * @throws InventarioFueraDeLimitesException Si la coordenada (x, y) consultada está fuera de la grilla.
     */
    public Item eliminarItem(int x, int y) {
        validarCoordenada(x, y);
        Item item = inventario.elemento(x, y);
        if (item == null) {
            throw new ItemNoEncontradoException("No hay item en (" + x + "," + y + ")");
        }
        Coordenada ancla = encontrarAnclaItem(item.getId());
        if (ancla == null) {
            throw new ItemNoEncontradoException("No se pudo encontrar el ancla del item en (" + x + "," + y + ")");
        }
        return borrarItemDesdeAncla(ancla.x, ancla.y);
    }

    /**
     * Borra un item del inventario a partir de su ancla (esquina superior izquierda).
     *
     * @param anclaX La coordenada x del ancla del item.
     * @param anclaY La coordenada y del ancla del item.
     * @return El item que fue borrado, o null si no había un item en esa ancla.
     */
    private Item borrarItemDesdeAncla(int anclaX, int anclaY) {
        Item item = inventario.elemento(anclaX, anclaY);
        if (item == null) return null;

        for (int i = anclaX; i < anclaX + item.getAncho(); i++) {
            for (int j = anclaY; j < anclaY + item.getAlto(); j++) {
                if (i < ancho && j < alto) {
                    inventario.asignar(i, j, null);
                }
            }
        }
        return item;
    }


    /**
     * Transfiere una lista de items al inventario como una única transacción atómica.
     * <p>
     * <b>Éxito:</b> El inventario tiene espacio suficiente para colocar secuencialmente cada item de la lista.
     * <p>
     * <b>Fallo:</b> El inventario debe revertirse totalmente a como estaba antes de llamar a este método.
     *
     * @param items La lista de items a transferir.
     * @throws InventarioLlenoException Si el inventario se queda sin espacio antes de que se procese toda la lista.
     * @throws ItemDuplicadoException   Si el ID de un item entrante ya existe en el inventario, o si la lista
     *                                  entrante contiene duplicados.
     */
    public void transferirItems(VectorDinamico<Item> items) {

        VectorDinamico<Item> colocados = new VectorDinamico<>();
        try {
            for (int i = 0; i < items.tamanio(); i++) {
                colocarItem(items.obtener(i));
                colocados.agregar(items.obtener(i));
            }
        } catch (InventarioLlenoException | ItemDuplicadoException e) {

            for (int i = 0; i < colocados.tamanio(); i++)
                eliminarItem(colocados.obtener(i).getId());
            throw e;
        }
    }

    /**
     * Verifica si un ID de item ya ha sido guardado en la lista de IDs.
     *
     * @param ids El vector de IDs guardados.
     * @param id  El ID a verificar.
     * @return true si el ID ya fue guardado, false en caso contrario.
     */
    private boolean idYaGuardado(VectorDinamico<Integer> ids, int id) {
        for (int i = 0; i < ids.tamanio(); i++) {
            if (ids.obtener(i) == id) {
                return true;
            }
        }
        return false;
    }

    /**
     * Guarda el estado actual del inventario en un archivo.
     * <p>
     * El formato es específico de la implementación, pero debe soportar la reconstrucción completa del estado.
     *
     * @param ruta La ruta al archivo donde se guardará el inventario.
     */
    public void guardar(String ruta) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ruta))) {
            VectorDinamico<Integer> idsGuardados = new VectorDinamico<>();
            for (int y = 0; y < alto; y++) {
                for (int x = 0; x < ancho; x++) {
                    Item item = inventario.elemento(x, y);
                    if (item != null && !idYaGuardado(idsGuardados, item.getId())) {
                        writer.write(item.getId() + "," + item.getAncho() + "," + item.getAlto() + "," + x + "," + y);
                        writer.newLine();
                        idsGuardados.agregar(item.getId());
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el inventario", e);
        }
    }

    /**
     * Carga el estado del inventario desde un archivo.
     * <p>
     * <b>Éxito:</b> El inventario se reconstruye por completo.
     * <p>
     * <b>Fallo:</b> El inventario permanece vacío.
     *
     * @param filepath La ruta al archivo a cargar.
     * @throws ArchivoNoExistenteException Si la ruta del archivo no existe.
     * @throws RuntimeException            Si ocurre un error de formato o de I/O durante la carga.
     */
    public void cargar(String filepath) {
        File file = new File(filepath);
        if (!file.exists()) {
            throw new ArchivoNoExistenteException("El archivo no existe en la ruta: " + filepath);
        }

        for (int i = 0; i < ancho; i++) {
            for (int j = 0; j < alto; j++) {
                inventario.asignar(i, j, null);
            }
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                int id = Integer.parseInt(parts[0]);
                int anchoItem = Integer.parseInt(parts[1]);
                int altoItem = Integer.parseInt(parts[2]);
                int x = Integer.parseInt(parts[3]);
                int y = Integer.parseInt(parts[4]);
                Item item = new Item(id, anchoItem, altoItem, Rareza.NORMAL);
                colocarItem(x, y, item);
            }
        } catch (Exception e) {
            for (int i = 0; i < ancho; i++) {
                for (int j = 0; j < alto; j++) {
                    inventario.asignar(i, j, null);
                }
            }
            throw new RuntimeException("Falló la carga del inventario. El inventario ha sido vaciado.", e);
        }
    }

    /**
     * Encuentra la coordenada de la esquina superior izquierda de un item por su ID.
     *
     * @param id El ID del item a buscar.
     * @return Un objeto Coordenada con las coordenadas (x, y) o null si no se encuentra.
     */
    private Coordenada encontrarCoordenadasItem(int id) {
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                Item item = inventario.elemento(x, y);
                if (item != null && item.getId() == id) {
                    for (int j = 0; j < alto; j++) {
                        for (int i = 0; i < ancho; i++) {
                            if (inventario.elemento(i, j) == item) {
                                return new Coordenada(i, j);
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * Encuentra la coordenada de anclaje (esquina superior izquierda) de un item por su ID.
     *
     * @param id El ID del item a buscar.
     * @return Un objeto Coordenada con las coordenadas del ancla (x, y), o null si no se encuentra el item.
     */
    private Coordenada encontrarAnclaItem(int id) {
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                Item item = inventario.elemento(x, y);
                if (item != null && item.getId() == id) {
                    boolean esAncla = (y == 0 || inventario.elemento(x, y - 1) != item) &&
                            (x == 0 || inventario.elemento(x - 1, y) != item);
                    if (esAncla) {
                        return new Coordenada(x, y);
                    }
                }
            }
        }
        return null;
    }


    /**
     * Mueve un item de su posición actual a una nueva coordenada (x, y).
     * <p>
     * Esta operación es atómica. Si el item no puede ser colocado en la nueva
     * posición (ej. por espacio ocupado), se revierte la operación y el item
     * vuelve a su lugar original.
     *
     * @param id     El ID del item a mover.
     * @param nuevoX La nueva coordenada x de la esquina superior izquierda.
     * @param nuevoY La nueva coordenada y de la esquina superior izquierda.
     * @throws ItemNoEncontradoException         Si no existe ningún item con el ID dado.
     * @throws EspacioOcupadoException           Si la nueva posición ya está ocupada.
     * @throws InventarioFueraDeLimitesException Si la nueva posición está fuera de los límites.
     */
    public void moverItem(int id, int nuevoX, int nuevoY) {
        Coordenada posOriginal = encontrarCoordenadasItem(id);
        if (posOriginal == null) {
            throw new ItemNoEncontradoException("No se encontró el item con el ID " + id);
        }

        Item item = eliminarItem(id);

        try {
            colocarItem(nuevoX, nuevoY, item);
        } catch (Exception e) {
            colocarItem(posOriginal.x, posOriginal.y, item);
            throw e;
        }
    }

    public String toString() {
        return this.inventario.toString();
    }
}