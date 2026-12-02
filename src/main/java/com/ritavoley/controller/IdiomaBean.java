package com.ritavoley.controller;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import java.util.Locale;
@Named @SessionScoped
public class IdiomaBean implements Serializable {
    private String idioma="es";
    public String getIdioma(){return idioma;}
    public Locale getLocale(){return Locale.forLanguageTag(idioma);}
    public String cambiar(String codigo){
        idioma="en".equals(codigo)?"en":"es";
        FacesContext.getCurrentInstance().getViewRoot().setLocale(getLocale());
        return null;
    }
}
