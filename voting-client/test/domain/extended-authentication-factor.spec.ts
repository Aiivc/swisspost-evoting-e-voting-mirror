/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ExtendedAuthenticationFactor} from "../../src/domain/extended-authentication-factor";
import {ExtendedAuthenticationFactorType} from "../../src/domain/extended-authentication-factor-type";
import {NullPointerError} from "crypto-primitives-ts/lib/esm/error/null_pointer_error";
import {IllegalArgumentError} from "crypto-primitives-ts/lib/esm/error/illegal_argument_error";

describe("ExtendedAuthenticationFactor", function (): void {

	describe("constructor with valid arguments", function (): void {

		test.each([
			["1990-01-15", ExtendedAuthenticationFactorType.BIRTH_DATE],
			["2000-12-31", ExtendedAuthenticationFactorType.BIRTH_DATE],
			["1944-06-01", ExtendedAuthenticationFactorType.BIRTH_DATE],
			["1990", ExtendedAuthenticationFactorType.BIRTH_YEAR],
			["2000", ExtendedAuthenticationFactorType.BIRTH_YEAR],
			["1234567890ABCDEF1234567890ABCDEF", ExtendedAuthenticationFactorType.E_GOV_TOKEN],
			["ABCDEFBCDEFACDEFABDEFABCEFABCDFA", ExtendedAuthenticationFactorType.E_GOV_TOKEN],
			["12345678901234567890123456789012", ExtendedAuthenticationFactorType.E_GOV_TOKEN]
		])("with value %s and type %s should create instance", function (value: string, type: ExtendedAuthenticationFactorType): void {
			const factor = new ExtendedAuthenticationFactor(value, type);

			expect(factor.value).toBe(value);
			expect(factor.type).toBe(type);
		});

	});

	describe("constructor with null arguments", function (): void {

		test("with null value should throw NullPointerError", function (): void {
			expect(() => new ExtendedAuthenticationFactor(null, ExtendedAuthenticationFactorType.BIRTH_DATE))
				.toThrow(NullPointerError);
		});

		test("with null type should throw Error", function (): void {
			expect(() => new ExtendedAuthenticationFactor("1990-01-15", null))
				.toThrow();
		});

	});

	describe("constructor with mismatched value and type", function (): void {

		test.each([
			["1990", ExtendedAuthenticationFactorType.BIRTH_DATE, "birth year value with BIRTH_DATE type"],
			["1990-01-15", ExtendedAuthenticationFactorType.BIRTH_YEAR, "birth date value with BIRTH_YEAR type"],
			["1990-01-15", ExtendedAuthenticationFactorType.E_GOV_TOKEN, "birth date value with E_GOV_TOKEN type"],
			["1990", ExtendedAuthenticationFactorType.E_GOV_TOKEN, "birth year value with E_GOV_TOKEN type"],
			["1234567890ABCDEF1234567890ABCDEF", ExtendedAuthenticationFactorType.BIRTH_DATE, "eGov token value with BIRTH_DATE type"],
			["1234567890ABCDEF1234567890ABCDEF", ExtendedAuthenticationFactorType.BIRTH_YEAR, "eGov token value with BIRTH_YEAR type"],
			["invalid", ExtendedAuthenticationFactorType.BIRTH_DATE, "invalid format value"],
			["", ExtendedAuthenticationFactorType.BIRTH_DATE, "empty string value"]
		])("with %s (%s) should throw IllegalArgumentError", function (value: string, type: ExtendedAuthenticationFactorType): void {
			expect(() => new ExtendedAuthenticationFactor(value, type))
				.toThrow(IllegalArgumentError);
		});

	});

	describe("value getter", function (): void {

		test.each([
			["2000-12-31", ExtendedAuthenticationFactorType.BIRTH_DATE],
			["1944", ExtendedAuthenticationFactorType.BIRTH_YEAR],
			["1234567890ABCDEF1234567890ABCDEF", ExtendedAuthenticationFactorType.E_GOV_TOKEN]
		])("should return the value %s passed to constructor", function (value: string, type: ExtendedAuthenticationFactorType): void {
			const factor = new ExtendedAuthenticationFactor(value, type);

			expect(factor.value).toBe(value);
		});

	});

	describe("type getter", function (): void {

		test.each([
			["1944-06-01", ExtendedAuthenticationFactorType.BIRTH_DATE],
			["1944", ExtendedAuthenticationFactorType.BIRTH_YEAR],
			["12345678901234567890123456789012", ExtendedAuthenticationFactorType.E_GOV_TOKEN]
		])("should return the type %s passed to constructor", function (value: string, type: ExtendedAuthenticationFactorType): void {
			const factor = new ExtendedAuthenticationFactor(value, type);

			expect(factor.type).toBe(type);
			expect(factor.type.equals(type)).toBe(true);
		});

	});

});
