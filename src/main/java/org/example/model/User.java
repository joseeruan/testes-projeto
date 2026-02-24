package org.example.model;

public class User {

    private Long id;
    private String name;
    private String gender;
    private String rg;
    private String cpf;
    private String phone;
    private String address;
    private String birthDate;
    private String email;
    private String password;
    private String documentPhotoPath;
    private String crm;

    public User() {
    }

    public User(String name, String email, String cpf, String phone) {
        this.name = name;
        this.email = email;
        this.cpf = cpf;
        this.phone = phone;
    }

    public User(Long id, String name, String gender, String rg, String cpf, 
                String phone, String address, String birthDate, String email, 
                String password, String documentPhotoPath, String crm) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.rg = rg;
        this.cpf = cpf;
        this.phone = phone;
        this.address = address;
        this.birthDate = birthDate;
        this.email = email;
        this.password = password;
        this.documentPhotoPath = documentPhotoPath;
        this.crm = crm;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getRg() { return rg; }
    public void setRg(String rg) { this.rg = rg; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDocumentPhotoPath() { return documentPhotoPath; }
    public void setDocumentPhotoPath(String documentPhotoPath) { this.documentPhotoPath = documentPhotoPath; }

    public String getCrm() { return crm; }
    public void setCrm(String crm) { this.crm = crm; }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", cpf='" + cpf + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;
        if (id != null ? !id.equals(user.id) : user.id != null) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}