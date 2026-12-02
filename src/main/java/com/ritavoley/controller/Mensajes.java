package com.ritavoley.controller;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import java.util.ResourceBundle;
final class Mensajes {
    static void mostrar(FacesMessage.Severity nivel,String clave){
        FacesContext ctx=FacesContext.getCurrentInstance();
        String texto=ResourceBundle.getBundle("i18n.messages",ctx.getViewRoot().getLocale()).getString(clave);
        ctx.addMessage(null,new FacesMessage(nivel,texto,null));
    }
}
