import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class ProcesadorFacturacionOptimizado {

    private static final double DESCUENTO_VIP = 0.15;
    private static final double UMBRAL_INFORME = 100;
    private static final String SEPARADOR_CAMPOS = ";";

    public String generarInforme(List<String> pedidos, List<String> clientesVip, double impuesto) {
        Set<String> vipSet = new HashSet<>(clientesVip);
        StringBuilder resultado = new StringBuilder();
        int contador = 0;
        double totalGlobal = 0;

        for (int i = 0; i < pedidos.size(); i++) {
            String[] datos = pedidos.get(i).split(SEPARADOR_CAMPOS);
            String idCliente = datos[0];
            double importe = Double.parseDouble(datos[1]);

            double importeFinal = calcularImporteFinal(importe, vipSet.contains(idCliente), impuesto);
            totalGlobal += importeFinal;

            if (importeFinal > UMBRAL_INFORME) {
                contador++;
                agregarLineaPedido(resultado, i, idCliente, importeFinal);
            }
        }

        agregarResumen(resultado, contador, totalGlobal);
        return resultado.toString();
    }

    private double calcularImporteFinal(double importe, boolean esVip, double impuesto) {
        double importeFinal = esVip ? importe - (importe * DESCUENTO_VIP) : importe;
        return importeFinal + (importeFinal * impuesto);
    }

    private void agregarLineaPedido(StringBuilder sb, int indice, String idCliente, double importeFinal) {
        sb.append("Pedido [").append(indice)
          .append("] Cliente: ").append(idCliente)
          .append(" -> Total: ").append(importeFinal)
          .append('\n');
    }

    private void agregarResumen(StringBuilder sb, int contador, double totalGlobal) {
        sb.append("RESUMEN: ").append(contador)
          .append(" pedidos superiores a 100€. Total: ").append(totalGlobal);
    }
}
