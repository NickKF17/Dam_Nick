import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;
import java.lang.management.MemoryType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Tuve que pedirle ayuuda a la IA para crear este .java
 * Prueba de carga: 50.000 pedidos y 10.000 clientes (2.000 de ellos VIP).

 * Uso
 *   java CargaTest legacy        -> ejecuta solo la versión original
 *   java CargaTest optimizado    -> ejecuta solo la versión optimizada
 *   java CargaTest comparar      -> ejecuta ambas y verifica que la salida es idéntica
 */
public class CargaTest {

    static final int NUM_PEDIDOS = 50_000;
    static final int NUM_CLIENTES = 10_000;
    static final int NUM_VIP = 2_000;
    static final double IMPUESTO = 0.21;

    public static void main(String[] args) throws Exception {
        String modo = args.length > 0 ? args[0] : "comparar";
        int pausa = args.length > 1 ? Integer.parseInt(args[1]) : 0;

        // Datos deterministas (misma semilla => mismos datos en cada ejecución)
        Random rnd = new Random(42);
        List<String> clientes = new ArrayList<>();
        for (int i = 0; i < NUM_CLIENTES; i++) {
            clientes.add("CLI" + i);
        }
        List<String> clientesVip = new ArrayList<>(clientes.subList(0, NUM_VIP));
        List<String> pedidos = new ArrayList<>();
        for (int i = 0; i < NUM_PEDIDOS; i++) {
            String id = clientes.get(rnd.nextInt(NUM_CLIENTES));
            double importe = Math.round((10 + rnd.nextDouble() * 190) * 100.0) / 100.0;
            pedidos.add(id + ";" + importe);
        }

        if (pausa > 0) {
            System.out.println("Esperando " + pausa + " s: conecta VisualVM al proceso ahora...");
            Thread.sleep(pausa * 1000L);
        }

        String salidaLegacy = null;
        String salidaOpt = null;

        if (modo.equals("legacy") || modo.equals("comparar")) {
            salidaLegacy = medir("LEGACY", () ->
                    new ProcesadorFacturacionLegacy().generarInforme(pedidos, clientesVip, IMPUESTO));
        }
        if (modo.equals("optimizado") || modo.equals("comparar")) {
            salidaOpt = medir("OPTIMIZADO", () ->
                    new ProcesadorFacturacionOptimizado().generarInforme(pedidos, clientesVip, IMPUESTO));
        }
        if (salidaLegacy != null && salidaOpt != null) {
            System.out.println("Salida idéntica: " + salidaLegacy.equals(salidaOpt));
        }
    }

    interface Tarea { String ejecutar(); }

    static String medir(String nombre, Tarea tarea) {
        com.sun.management.ThreadMXBean tmx =
                (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long tid = Thread.currentThread().getId();
        for (MemoryPoolMXBean p : ManagementFactory.getMemoryPoolMXBeans()) {
            if (p.getType() == MemoryType.HEAP) p.resetPeakUsage();
        }
        long alloc0 = tmx.getThreadAllocatedBytes(tid);
        long t0 = System.nanoTime();
        String salida = tarea.ejecutar();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        long alloc = (tmx.getThreadAllocatedBytes(tid) - alloc0) / (1024 * 1024);
        long pico = 0;
        for (MemoryPoolMXBean p : ManagementFactory.getMemoryPoolMXBeans()) {
            if (p.getType() == MemoryType.HEAP) pico += p.getPeakUsage().getUsed();
        }
        System.out.printf("[%s] tiempo=%d ms | asignado_total=%d MB | pico_heap=%d MB | salida=%d chars | hash=%d%n",
                nombre, ms, alloc, pico / (1024 * 1024), salida.length(), salida.hashCode());
        return salida;
    }
}
