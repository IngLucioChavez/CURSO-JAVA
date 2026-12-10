package org.lchavez.patrones.structural.facade.facade;

import org.lchavez.patrones.structural.facade.subsystem.InventoryService;
import org.lchavez.patrones.structural.facade.subsystem.PaymentService;
import org.lchavez.patrones.structural.facade.subsystem.ShippingService;
import java.util.Locale;
import java.util.Objects;

//-- FACADE: única puerta de entrada al subsistema; coordina los tres servicios.
public class OrderFacade {

    //-- Composición: la fachada usa los servicios, no hereda de ellos.
    private final InventoryService inventory;
    private final PaymentService payment;
    private final ShippingService shipping;

    // NOTESE!
    //-- Inyección por constructor + requireNonNull: falla pronto y permite sustituir servicios (pruebas).
    public OrderFacade(InventoryService inventory, PaymentService payment, ShippingService shipping) {
        Objects.requireNonNull(inventory,"servicio de inventario nulo");
        Objects.requireNonNull(payment,"servicio de pago nulo");
        Objects.requireNonNull(shipping,"servicio de envío nulo");
        this.inventory = inventory;
        this.payment = payment;
        this.shipping = shipping;
    }

    //-- Un solo método público: el cliente no conoce el orden ni los pasos internos.
    public void buy(String clave, double price){

        //-- Valida la entrada: clave no nula ni vacía.
        Objects.requireNonNull(clave,"clave de producto nula");
        if( clave.trim().isEmpty() )
            throw new IllegalArgumentException("clave de producto vacía");
        // NOTESE!
        //-- !(price > 0) rechaza cero, negativos y NaN (NaN <= 0 sería false y pasaría). isInfinite rechaza infinitos.
        //-- En producción el importe sería un BigDecimal (con compareTo(BigDecimal.ZERO) > 0), no un double.
        if( !(price > 0) || Double.isInfinite(price) )
            throw new IllegalArgumentException("precio fuera de rango permitido");

        //-- Si no hay stock se corta antes de cobrar: no se cobra nada.
        if( inventory.hasStock(clave) ){
            // NOTESE!
            //-- Orden: reservar -> cobrar -> enviar. Cobrar antes de reservar sería peligroso.
            //-- Pendiente de producción: si charge o schedule fallan, la reserva queda sin liberar (compensación / Saga / Command).
            inventory.reserve(clave);
            payment.charge(price);
            shipping.schedule(clave);
        } else
            //-- La fachada solo coordina; la regla de stock vive en el subsistema.
            throw new IllegalStateException(String.format(Locale.ROOT,"sin stock del producto con clave [%s]",clave));
    }

}
