package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp_challenges")
public class OtpChallenge {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "challenge_token", nullable = false, unique = true, length = 36)
	private String challengeToken;

	@Column(name = "usuario_id", nullable = false)
	private Integer usuarioId;

	@Column(name = "codigo_hash", nullable = false, length = 60)
	private String codigoHash;

	@Column(name = "expira_en", nullable = false)
	private LocalDateTime expiraEn;

	@Column(nullable = false)
	private Boolean usado = false;

	@Column(nullable = false)
	private Integer intentos = 0;

	@Column(name = "creado_en", nullable = false)
	private LocalDateTime creadoEn = LocalDateTime.now();

	public OtpChallenge() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }

	public String getChallengeToken() { return challengeToken; }
	public void setChallengeToken(String challengeToken) { this.challengeToken = challengeToken; }

	public Integer getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

	public String getCodigoHash() { return codigoHash; }
	public void setCodigoHash(String codigoHash) { this.codigoHash = codigoHash; }

	public LocalDateTime getExpiraEn() { return expiraEn; }
	public void setExpiraEn(LocalDateTime expiraEn) { this.expiraEn = expiraEn; }

	public Boolean getUsado() { return usado; }
	public void setUsado(Boolean usado) { this.usado = usado; }

	public Integer getIntentos() { return intentos; }
	public void setIntentos(Integer intentos) { this.intentos = intentos; }

	public LocalDateTime getCreadoEn() { return creadoEn; }
	public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

}
