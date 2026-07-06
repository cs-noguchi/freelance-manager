package com.cursorpractice.app.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ClientForm {

    @NotBlank(message = "取引先名は必須です")
    @Size(max = 200, message = "取引先名は200文字以内で入力してください")
    private String name;

    @Size(max = 100, message = "担当者名は100文字以内で入力してください")
    private String contactName;

    @Email(message = "メールアドレスの形式が正しくありません")
    @Size(max = 255)
    private String email;

    @Size(max = 50)
    private String phone;

    private String address;
    private String note;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
