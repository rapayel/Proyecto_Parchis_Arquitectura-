/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;

/**
 *
 * @author Edgar Urias
 */
public class Avatar {
    private int idAvatar;
    private String urlAvatar;
    private String nombreAvatar;

    public Avatar(int idAvatar, String urlAvatar, String nombreAvatar) {
        this.idAvatar = idAvatar;
        this.urlAvatar = urlAvatar;
        this.nombreAvatar = nombreAvatar;
    }

    public int getIdAvatar() {
        return idAvatar;
    }

    public void setIdAvatar(int idAvatar) {
        this.idAvatar = idAvatar;
    }

    public String getUrlAvatar() {
        return urlAvatar;
    }

    public void setUrlAvatar(String urlAvatar) {
        this.urlAvatar = urlAvatar;
    }

    public String getNombreAvatar() {
        return nombreAvatar;
    }

    public void setNombreAvatar(String nombreAvatar) {
        this.nombreAvatar = nombreAvatar;
    }
}
