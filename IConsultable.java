/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package escolarr;

/**
 *
 * @author LAB-USR-LNORTE
 */
import java.util.List;

/** Interfaz del diagrama: quien puede consultar notas y asistencias. */
public interface IConsultable {
    List<Nota> consultarNotas();

    List<Asistencia> consultarAsistencias();
}