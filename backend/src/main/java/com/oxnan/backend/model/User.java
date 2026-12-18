package com.oxnan.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="users")
public class User
{
    @Id
    private String Id;

    @Indexed(unique=true)
    private String Email;

    private String Name;
    private String PictureUrl;
    private Role Role;

    public User()
    {
    }

    public User(String Email, String Name, String PictureUrl, Role Role)
    {
        this.Email=Email;
        this.Name=Name;
        this.PictureUrl=PictureUrl;
        this.Role=Role;
    }

    public String getId() {return Id;}

    public void setId(String Id) {this.Id=Id;}

    public String getEmail() {return Email;}

    public void setEmail(String Email) {this.Email=Email;}

    public String getName() {return Name;}

    public void setName(String Name) {this.Name=Name;}

    public String getPictureUrl() {return PictureUrl;}

    public void setPictureUrl(String PictureUrl) {this.PictureUrl=PictureUrl;}

    public Role getRole() {return Role;}

    public void setRole(Role Role) {this.Role=Role;}
}