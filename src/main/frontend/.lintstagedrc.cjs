module.exports = {
	'**/*.{js,jsx,ts,tsx,css,scss,html,md,json}': () => ['npm run format'],
	'**/*.{js,jsx,ts,tsx}': () => ['npm run lint:fix', 'npm run ts:check'],
};
