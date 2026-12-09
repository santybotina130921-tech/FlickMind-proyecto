package com.example.demo.security;

import java.text.Normalizer;
import java.util.Locale;

public final class Texto {

	private Texto() {
	}

	public static String normalizar(String s) {
		if (s == null) {
			return "";
		}
		String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return n.toLowerCase(Locale.ROOT).trim();
	}
}
