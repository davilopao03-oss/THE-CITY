package modelo;

import java.util.EnumMap;
import java.util.Map;

public class Resistencias {

    private Map<TipoDano, Float> multHp = new EnumMap<>(TipoDano.class);
    private Map<TipoDano, Float> multStagger = new EnumMap<>(TipoDano.class);

    public Resistencias() {
        for (TipoDano tipo : TipoDano.values()) {
            multHp.put(tipo, 1.0f);
            multStagger.put(tipo, 1.0f);
        }
    }

    public Resistencias setHp(TipoDano tipo, float multiplicador) {
        multHp.put(tipo, multiplicador);
        return this;
    }

    public Resistencias setStagger(TipoDano tipo, float multiplicador) {
        multStagger.put(tipo, multiplicador);
        return this;
    }

    public float getHp(TipoDano tipo) {
        return multHp.getOrDefault(tipo, 1.0f);
    }

    public float getStagger(TipoDano tipo) {
        return multStagger.getOrDefault(tipo, 1.0f);
    }

    public Resistencias copiar() {
        Resistencias copia = new Resistencias();
        copia.multHp.putAll(this.multHp);
        copia.multStagger.putAll(this.multStagger);
        return copia;
    }
}