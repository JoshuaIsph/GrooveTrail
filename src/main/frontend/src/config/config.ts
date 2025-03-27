/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import globalAxios from 'axios';
export const BEARER_TOKEN_LOCAL_STORAGE_KEY = 'bearerToken';

export const API_BASE_URL: string = import.meta.env.VITE_BACKEND_SERVER_URL as string;

// Configure the global axios which is used by the generated API
globalAxios.defaults.baseURL = API_BASE_URL;

// Add a request interceptor to add the bearer token to all requests if available
globalAxios.interceptors.request.use(
	(request) => {
		const accessToken = localStorage.getItem(BEARER_TOKEN_LOCAL_STORAGE_KEY);
		if (accessToken) {
			request.headers.Authorization = `Bearer ${accessToken}`;
		}
		return request;
	},
	(error) => {
		return Promise.reject(error instanceof Error ? error : new Error(String(error)));
	}
);
