package com.oxnan.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document(collection="users")
public class User
{
    @Id
    private String id;

    @Indexed(unique=true)
    @Field("Email")
    private String email;

    @Field("Name")
    private String name;

    @Field("PictureUrl")
    private String pictureUrl;

    @Field("Role")
    private Role role;

    public User()
    {
    }

    public User(String email, String name, String pictureUrl, Role role)
    {
        this.email = email;
        this.name = name;
        this.pictureUrl = pictureUrl;
        this.role = role;
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getPictureUrl() { return pictureUrl; }

    public void setPictureUrl(String pictureUrl) { this.pictureUrl = pictureUrl; }

    public Role getRole() { return role; }

    public void setRole(Role role) { this.role = role; }
}