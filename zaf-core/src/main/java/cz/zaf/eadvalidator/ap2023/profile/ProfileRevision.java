package cz.zaf.eadvalidator.ap2023.profile;

/**
 * Revize profilu EAD3 MV ČR.
 *
 * Hodnoty jsou seřazeny chronologicky, na pořadí závisí
 * {@link #isAtLeast(ProfileRevision)}. Novou revizi je nutné přidat na konec.
 */
public enum ProfileRevision {
	// profil platný od června 2023 do února 2024
	CZ_EAD3_PROFILE_20230601,
	// profil platný od března 2024
	CZ_EAD3_PROFILE_20240301,
	// profil platný od května 2026
	CZ_EAD3_PROFILE_20260501,
	;

	/**
	 * Revize je stejná nebo novější než zadaná.
	 */
	public boolean isAtLeast(ProfileRevision other) {
		return compareTo(other) >= 0;
	}
}
