package com.payclear.persistencia;

import com.payclear.modelo.Grupo;
import java.io.IOException;
import java.util.List;

/**
 * @author Equipo PayClear
 */
public interface RepositorioPayClear {

    List<Grupo> cargarGrupos() throws IOException;

    void guardarGrupos(List<Grupo> grupos) throws IOException;
}