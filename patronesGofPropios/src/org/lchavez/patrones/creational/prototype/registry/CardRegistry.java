package org.lchavez.patrones.creational.prototype.registry;

import org.lchavez.patrones.creational.prototype.amex.Amex;
import org.lchavez.patrones.creational.prototype.core.Card;
import org.lchavez.patrones.creational.prototype.visa.Visa;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
//-- Registry: guarda un prototipo por clave y entrega copias, nunca el original.
public class CardRegistry {
    //-- Map.of / List.of: Java 9+; en Java 8, HashMap con bloque static / Collections.emptyList().
    //-- Map.of es inmutable: nadie puede sustituir las plantillas.
    private static final Map<String, Card> prototipos = Map.of(
            "visa",new Visa("xxxx", List.of()),
            "amex",new Amex("xxxx",List.of())
    );
    //-- formatted(): Java 15+; en Java 8, String.format.
    // NOTESE! base.copy(), nunca base:
    //-- si se devolviera la plantilla, los cambios del cliente la alterarían.
    public static Card get(final String tipo){
        Objects.requireNonNull(tipo,"el tipo es nulo");
        Card base = prototipos.get(tipo.trim().toLowerCase(Locale.ROOT));
        if( base == null )
            throw new IllegalArgumentException("Prototipo [%s] no existe".formatted(tipo));
        return base.copy();
    }

}
