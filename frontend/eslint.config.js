// eslint.config.js
import js from '@eslint/js';
import globals from 'globals';
import react from 'eslint-plugin-react';
import reactHooks from 'eslint-plugin-react-hooks';
import prettier from 'eslint-config-prettier';

export default [
    // Ignore build artifacts
    { ignores: ['dist/**', 'build/**', 'coverage/**'] },

    // Base JS recommended rules
    js.configs.recommended,

    // React + Hooks (flat) on your src
    {
        files: ['src/**/*.{js,jsx}'],
        languageOptions: {
            ecmaVersion: 'latest',
            sourceType: 'module',
            globals: {
                ...globals.browser,
                ...globals.node,
            },
            parserOptions: { ecmaFeatures: { jsx: true } },
        },
        plugins: {
            react,
            'react-hooks': reactHooks,
        },
        settings: { react: { version: 'detect' } },
        rules: {
            // React recommended
            ...react.configs.recommended.rules,
            // Hooks rules
            ...reactHooks.configs.recommended.rules,

            // Your preferences
            'react/react-in-jsx-scope': 'off',
            'react/prop-types': 'off',
        },
    },

    // Turn off stylistic rules that conflict with Prettier
    prettier,
];
