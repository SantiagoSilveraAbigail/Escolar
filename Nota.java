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

public class Nota implements Serializable {
    private static final long serialVersionUID = 1L;

    private final double valor;
    private final String periodo;
    private final String tipoEvaluacion;

    public Nota(double valor, String periodo, String tipoEvaluacion) {
        if (Double.isNaN(valor) || valor < 0 || valor > 20) {
            throw new IllegalArgumentException("La nota debe estar entre 0 y 20");
        }
        if (periodo == null || periodo.isBlank() || tipoEvaluacion == null || tipoEvaluacion.isBlank()) {
            throw new IllegalArgumentException("Periodo y tipo de evaluación son obligatorios");
        }
        this.valor = valor;
        this.periodo = periodo;
        this.tipoEvaluacion = tipoEvaluacion;
    }

    public double getValor() {
        return valor;
    }

    public String getPeriodo() {
        return periodo;
    }

    public String getTipoEvaluacion() {
        return tipoEvaluacion;
    }
}