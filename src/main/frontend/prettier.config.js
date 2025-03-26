const prettierConfig = {
	plugins: ['prettier-plugin-organize-imports', 'prettier-plugin-tailwindcss'],
	tailwindFunctions: ['cva', 'cn'],
	useTabs: true,
	printWidth: 120,
	tabWidth: 2,
	singleQuote: true,
	trailingComma: 'es5',
	singleAttributePerLine: true,
	semi: true,
	bracketSpacing: true,
	bracketSameLine: false,
};

export default prettierConfig;
