/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pension implements Identificable {
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final Alumno alumno;
    private final String concepto;
    private final double monto;
    private final LocalDate fechaVencimiento;
    private final List<Pago> pagos = new ArrayList<>(); // composición: 1 pensión registra 0..* pagos

    public Pension(String codigo, Alumno alumno, String concepto, double monto, LocalDate fechaVencimiento) {
        if (alumno == null) {
            throw new IllegalArgumentException("Alumno no encontrado");
        }
        if (concepto == null || concepto.isBlank()) {
            throw new IllegalArgumentException("El concepto es obligatorio");
        }
        if (Double.isNaN(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria");
        }
        this.codigo = codigo;
        this.alumno = alumno;
        this.concepto = concepto.trim();
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public String getConcepto() {
        return concepto;
    }

    public double getMonto() {
        return monto;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public List<Pago> getPagos() {
        return Collections.unmodifiableList(pagos);
    }

    public double totalPagado() {
        double t = 0;
        for (Pago p : pagos) {
            t += p.getMonto();
        }
        return redondear(t);
    }

    public double calcularSaldo() {
        return Math.max(0, redondear(monto - totalPagado()));
    }

    public EstadoPension getEstado() {
        if (calcularSaldo() <= 0) {
            return EstadoPension.PAGADA;
        }
        if (fechaVencimiento.isBefore(LocalDate.now())) {
            return EstadoPension.VENCIDA;
        }
        return pagos.isEmpty() ? EstadoPension.PENDIENTE : EstadoPension.PARCIAL;
    }

    public void agregarPago(Pago pago) {
        if (pago.getMonto() > calcularSaldo() + 0.001) {
            throw new IllegalArgumentException("El pago supera el saldo pendiente (S/ " + calcularSaldo() + ")");
        }
        pagos.add(pago);
    }

    private static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
