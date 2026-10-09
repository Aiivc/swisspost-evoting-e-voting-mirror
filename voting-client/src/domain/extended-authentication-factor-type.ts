/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
export class ExtendedAuthenticationFactorType {

	static readonly BIRTH_DATE = new ExtendedAuthenticationFactorType("birthDate", /^\d{4}-\d{2}-\d{2}$/);
	static readonly BIRTH_YEAR = new ExtendedAuthenticationFactorType("birthYear", /^\d{4}$/);
	static readonly E_GOV_TOKEN = new ExtendedAuthenticationFactorType("eGovToken", /^[0-9A-F]{32}$/);

	private static readonly byName = new Map<string, ExtendedAuthenticationFactorType>([
		[ExtendedAuthenticationFactorType.BIRTH_DATE.name, ExtendedAuthenticationFactorType.BIRTH_DATE],
		[ExtendedAuthenticationFactorType.BIRTH_YEAR.name, ExtendedAuthenticationFactorType.BIRTH_YEAR],
		[ExtendedAuthenticationFactorType.E_GOV_TOKEN.name, ExtendedAuthenticationFactorType.E_GOV_TOKEN],
	]);

	private constructor(private readonly name: string, private readonly patternInternal: RegExp) {
	}

	public static from(name: string): ExtendedAuthenticationFactorType {
		const type = this.byName.get(name);
		if (!type) {
			throw new Error(`Unsupported extended authentication factor type. [name: ${name}]`);
		}
		return type;
	}

	public matches(value: string): boolean {
		return this.pattern.test(value);
	}

	public get pattern(): RegExp {
		return this.patternInternal;
	}

	public equals(other: ExtendedAuthenticationFactorType): boolean {
		return this.name === other.name;
	}

	public toString(): string {
		return this.name;
	}

}
