package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "control_parental")
public class ControlParental {

	@Id
	@Column(name = "usuario_id")
	private Integer usuarioId;

	@JsonIgnore
	@Column(name = "pin_hash", length = 60)
	private String pinHash;

	@Column(name = "permite_pg13", nullable = false)
	private Boolean permitePg13 = false;

	public ControlParental() {
	}

	public Integer getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

	public String getPinHash() { return pinHash; }
	public void setPinHash(String pinHash) { this.pinHash = pinHash; }

	public Boolean getPermitePg13() { return permitePg13; }
	public void setPermitePg13(Boolean permitePg13) { this.permitePg13 = permitePg13; }

}
