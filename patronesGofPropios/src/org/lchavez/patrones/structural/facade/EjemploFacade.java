package org.lchavez.patrones.structural.facade;

import org.lchavez.patrones.structural.facade.facade.OrderFacade;
import org.lchavez.patrones.structural.facade.subsystem.InventoryService;
import org.lchavez.patrones.structural.facade.subsystem.PaymentService;
import org.lchavez.patrones.structural.facade.subsystem.ShippingService;

public class EjemploFacade {
    public static void main(String[] args) {

        //-- El cliente crea la fachada con sus servicios (en un proyecto real los inyecta un contenedor).
        OrderFacade order = new OrderFacade(
                new InventoryService(),
                new PaymentService(),
                new ShippingService()
        );

        System.out.println();
        try {
            //-> Flujo normal: reserva, cobra y envía con una sola llamada.
            order.buy("AA1", 5463.23);
            System.out.println("\n===========\n");
            //-> Sin stock: lanza IllegalStateException y no se cobra nada.
            order.buy("AA10", 5463.23);
        } catch( IllegalStateException e ){
            //-- Se captura solo IllegalStateException (sin stock); las demás excepciones indican errores de uso.
            System.out.println(e.getMessage());
        }

    }
}
