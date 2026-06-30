/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {ExtendedAuthenticationFactorType} from "../../src/domain/extended-authentication-factor-type";

describe("ExtendedAuthenticationFactorType", function (): void {

	describe("from", function (): void {

		test.each([
			["birthDate", ExtendedAuthenticationFactorType.BIRTH_DATE],
			["birthYear", ExtendedAuthenticationFactorType.BIRTH_YEAR],
			["eGovToken", ExtendedAuthenticationFactorType.E_GOV_TOKEN]
		])("with %s should return corresponding type", function (name: string, expectedType: ExtendedAuthenticationFactorType): void {
			expect(ExtendedAuthenticationFactorType.from(name)).toBe(expectedType);
		});

		test.each([
			["unsupportedType", "Unsupported extended authentication factor type. [name: unsupportedType]"],
			["", "Unsupported extended authentication factor type. [name: ]"],
			["BIRTH_DATE", "Unsupported extended authentication factor type. [name: BIRTH_DATE]"],
			["birth_date", "Unsupported extended authentication factor type. [name: birth_date]"]
		])("with unsupported name %s should throw Error", function (name: string, expectedMessage: string): void {
			expect(() => ExtendedAuthenticationFactorType.from(name)).toThrow(new Error(expectedMessage));
		});

	});

	describe("matches", function (): void {

		describe("BIRTH_DATE", function (): void {

			test.each([
				"1990-01-15",
				"2000-12-31",
				"1944-06-01",
				"0000-00-00",
				"9999-99-99"
			])("with valid date format %s should return true", function (value: string): void {
				expect(ExtendedAuthenticationFactorType.BIRTH_DATE.matches(value)).toBe(true);
			});

			test.each([
				["19900115", "missing dashes"],
				["1990/01/15", "wrong separator"],
				["15-01-1990", "wrong order"],
				["199a-01-15", "contains letter"],
				["1990-1-15", "single digit month"],
				["1990-01-5", "single digit day"],
				["990-01-15", "three digit year"],
				["", "empty string"]
			])("with invalid format %s (%s) should return false", function (value: string): void {
				expect(ExtendedAuthenticationFactorType.BIRTH_DATE.matches(value)).toBe(false);
			});

		});

		describe("BIRTH_YEAR", function (): void {

			test.each([
				"1990",
				"2000",
				"1944",
				"0000",
				"9999"
			])("with valid year %s should return true", function (value: string): void {
				expect(ExtendedAuthenticationFactorType.BIRTH_YEAR.matches(value)).toBe(true);
			});

			test.each([
				["990", "three digits"],
				["19900", "five digits"],
				["199a", "contains letter"],
				["19 0", "contains space"],
				["", "empty string"]
			])("with invalid format %s (%s) should return false", function (value: string): void {
				expect(ExtendedAuthenticationFactorType.BIRTH_YEAR.matches(value)).toBe(false);
			});

		});

		describe("E_GOV_TOKEN", function (): void {

			test.each([
				"1234567890ABCDEF1234567890ABCDEF",
				"12345678901234567890123456789012",
				"ABCDEFABCDEFABCDEFABCDEFABCDEFAB",
				"00000000000000000000000000000000",
				"FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF"
			])("with valid 32 character alphanumeric token %s should return true", function (value: string): void {
				expect(ExtendedAuthenticationFactorType.E_GOV_TOKEN.matches(value)).toBe(true);
			});

			test.each([
				["1234567890ABCDEF1234567890ABCDE", "31 characters"],
				["1234567890ABCDEF1234567890ABCDEF1", "33 characters"],
				["1234567890ABCDEF1234567890ABC!@#", "special characters"],
				["123456789 ABCDEF1234567890ABCDEF", "contains space"],
				["1234567890ABCDE-123456789ABCDEF", "contains dash"],
				["", "empty string"]
			])("with invalid format %s (%s) should return false", function (value: string): void {
				expect(ExtendedAuthenticationFactorType.E_GOV_TOKEN.matches(value)).toBe(false);
			});

		});

	});

	describe("equals", function (): void {

		test.each([
			[ExtendedAuthenticationFactorType.BIRTH_DATE, ExtendedAuthenticationFactorType.BIRTH_DATE, true],
			[ExtendedAuthenticationFactorType.BIRTH_YEAR, ExtendedAuthenticationFactorType.BIRTH_YEAR, true],
			[ExtendedAuthenticationFactorType.E_GOV_TOKEN, ExtendedAuthenticationFactorType.E_GOV_TOKEN, true],
			[ExtendedAuthenticationFactorType.BIRTH_DATE, ExtendedAuthenticationFactorType.BIRTH_YEAR, false],
			[ExtendedAuthenticationFactorType.BIRTH_DATE, ExtendedAuthenticationFactorType.E_GOV_TOKEN, false],
			[ExtendedAuthenticationFactorType.BIRTH_YEAR, ExtendedAuthenticationFactorType.E_GOV_TOKEN, false]
		])("comparing %s with %s should return %s", function (type1: ExtendedAuthenticationFactorType, type2: ExtendedAuthenticationFactorType, expected: boolean): void {
			expect(type1.equals(type2)).toBe(expected);
		});

		test("from returns same instance as static property", function (): void {
			const fromBirthDate = ExtendedAuthenticationFactorType.from("birthDate");
			expect(fromBirthDate.equals(ExtendedAuthenticationFactorType.BIRTH_DATE)).toBe(true);
			expect(fromBirthDate).toBe(ExtendedAuthenticationFactorType.BIRTH_DATE);
		});

	});

	describe("toString", function (): void {

		test.each([
			[ExtendedAuthenticationFactorType.BIRTH_DATE, "birthDate"],
			[ExtendedAuthenticationFactorType.BIRTH_YEAR, "birthYear"],
			[ExtendedAuthenticationFactorType.E_GOV_TOKEN, "eGovToken"]
		])("%s toString should return %s", function (type: ExtendedAuthenticationFactorType, expectedName: string): void {
			expect(type.toString()).toBe(expectedName);
		});

	});

});
