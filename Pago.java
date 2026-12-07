/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.io.Serializable;
import java.time.LocalDate;

public class Pago implements Identificable {
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final LocalDate fecha = LocalDate.now();
    private final double monto;
    private final TipoPago metodo;
    private final String estado = "CONFIRMADO";

    public Pago(String codigo, double monto, TipoPago metodo) {
        if (Double.isNaN(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }
        if (metodo == null) {
            throw new IllegalArgumentException("El método de pago es obligatorio");
        }
        this.codigo = codigo;
        this.monto = monto;
        this.metodo = metodo;
    }

    @Override
    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public double getMonto() {
        return monto;
    }

    public TipoPago getMetodo() {
        return metodo;
    }

    public String getEstado() {
        return estado;
    }
}