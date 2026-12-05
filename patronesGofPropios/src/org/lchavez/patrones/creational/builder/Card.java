package org.lchavez.patrones.creational.builder;

//-- Product: objeto inmutable; solo se obtiene a través de CardBuilder.
public class Card {

    private final String cardType;
    private final String number;
    private final String name;
    private final int expires;
    private final boolean credit;

    //-- Builder (variante Bloch): clase anidada estática que acumula los datos paso a paso.
    public static class CardBuilder{

        // NOTESE! los campos son private y Card los lee igual:
        //-- private = accesible dentro de toda la clase top-level (Card + CardBuilder).
        private String cardType;
        private String number;
        private String name;
        private int expires;
        private boolean credit;

        //- obligatorios: cardType y number; el resto es opcional.
        public CardBuilder(String cardType, String number){
            this.cardType = cardType;
            this.number = number;
        }

        //-- Devuelven this para encadenar (fluent interface).
        public CardBuilder name(String name){
            this.name = name;
            return this;
        }

        public CardBuilder expires(int expires){
            this.expires = expires;
            return this;
        }

        public CardBuilder credit(boolean credit){
            this.credit = credit;
            return this;
        }

        //-- Único punto de creación: aquí iría la validación.
        public Card build(){
            return new Card(this);
        }

    }

    // NOTESE! es private para que solo el builder pueda crear una Card.
    private Card(CardBuilder cardBuilder){
        this.cardType = cardBuilder.cardType;
        this.number = cardBuilder.number;
        this.name = cardBuilder.name;
        this.expires = cardBuilder.expires;
        this.credit = cardBuilder.credit;
    }
    // NOTESE! campos final y sin setters:
    //-- la tarjeta es inmutable.
    public String getCardType() {
        return cardType;
    }

    public boolean isCredit() {
        return credit;
    }

    public int getExpires() {
        return expires;
    }

    public String getName() {
        return name;
    }

    public String getNumber() {
        return number;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        //-- formatted(): Java 15+; en Java 8, String.format.
        sb.append("CARD [hash: %s]%n".formatted(this.hashCode()));
        sb.append("type: %s%n".formatted(cardType));
        // NOTESE! en producción el número se enmascara (PCI); aquí es un dato falso.
        sb.append("number: %s%n".formatted(number));
        //-- Los opcionales sin valor no se imprimen.
        if( name != null)
            sb.append("name: %s%n".formatted(name));
        if( expires != 0 )
            sb.append("expires: %s%n".formatted(expires));

        sb.append("credit: %s%n".formatted(credit));

        return sb.toString();
    }
}
