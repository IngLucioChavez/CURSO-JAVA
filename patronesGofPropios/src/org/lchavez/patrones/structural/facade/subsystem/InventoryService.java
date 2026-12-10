package org.lchavez.patrones.structural.facade.subsystem;

import java.util.Locale;

//-- SUBSISTEMA: clase independiente; no sabe que existe una fachada.
public class InventoryService {

    public boolean hasStock(String clave) {
        // NOTESE!
        //-- Stub de prueba: "AA10" simula un producto sin stock para ver la rama de error.
        return !"AA10".equals(clave);
    }

    public void reserve(String clave) {
        //-- Locale.ROOT: el formato no depende del idioma del sistema.
        //-> Imprime: [Inventario] reservando producto [AA1]...
        System.out.println(String.format(Locale.ROOT, "[Inventario] reservando producto [%s]...",clave));
    }

}
