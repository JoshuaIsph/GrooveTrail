/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */

import { default as axios, default as globalAxios } from 'axios';
import { TLoginDTO } from '../DTO/LoginDTO';

// import {axiosInstance} from "../config/config";

// [ToDo] Define the response type from BE
type TLoginResponse = {
	status: number;
	data: {
		bearerToken: string;
	};
};

/**
 * Try to log in a user
 * @param login the login data of the user (username and password)
 *
 * @returns Promise with the status and data of the response
 * @throws Error if the request fails
 */
const tryUserLogin = async (login: TLoginDTO): Promise<TLoginResponse> => {
	try {
		// Send the request, await the response
		const response = await globalAxios.post(`/authentication/login`, {
			username: login.username,
			password: login.password,
		});

		// Return the response
		return {
			status: response.status,
			data: response.data as { bearerToken: string },
		};
	} catch (error: any) {
		if (axios.isAxiosError(error)) {
			console.error('Login error:', error.message);
			throw new Error(`Error logging in: ${error.response?.data}`);
		} else {
			throw new Error(`Error logging in: ${error}`);
		}
	}
};

export const LoginCrud = {
	tryUserLogin,
};
