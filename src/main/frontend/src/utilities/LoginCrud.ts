/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */

import {LoginDTO} from "../DTO/LoginDTO";
import axios from "axios";
import globalAxios from "axios";

// import {axiosInstance} from "../config/config";


/**
 * Try to log in a user
 * @param login the login data of the user (username and password)
 *
 * @returns Promise with the status and data of the response
 * @throws Error if the request fails
 */
const tryUserLogin = async (login: LoginDTO) => {
    try {
        // Send the request, await the response
        const response = await globalAxios.post(
            `/authentication/login`,
            {username: login.username, password: login.password});

        // Return the response
        return {status: response.status, data: response.data};

    } catch (error: any) {
        if (axios.isAxiosError(error)) {
            console.error('Login error:', error.message);
            throw new Error(`Error logging in: ${error.response?.data}`);
        } else {
            throw new Error(`Error logging in: ${error.message}`);
        }
    }
}

export const LoginCrud = {
    tryUserLogin
}
