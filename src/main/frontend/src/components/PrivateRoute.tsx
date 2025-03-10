/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import {Navigate, Outlet} from 'react-router-dom';
import {LoginsRoute} from '../routes';
import React, {useEffect} from 'react';
import {ProgressSpinner} from 'primereact/progressspinner';
import {useUser} from "../Contexts/AuthenticatedUserContext";

/**
 * Private route component that checks if the user is authenticated. Used to protect routes.
 */
const PrivateRoute = () => {

    const {userIsAuthenticated} = useUser();

    enum AuthStatus {
        AUTHENTICATED = 200,
        UNAUTHENTICATED = 401,
        UNKNOWN = 0
    }

    const [isAuthenticated, setIsAuthenticated] = React.useState<AuthStatus>(AuthStatus.UNKNOWN);

    useEffect(() => {
        const checkAuth = async () => {
            try {
                const isAuthenticated = await userIsAuthenticated();

                if (isAuthenticated) {
                    setIsAuthenticated(AuthStatus.AUTHENTICATED);
                } else {
                    setIsAuthenticated(AuthStatus.UNAUTHENTICATED);
                }
            } catch (error) {
                setIsAuthenticated(AuthStatus.UNKNOWN);
            }

        }
        checkAuth();
    });

    if (isAuthenticated === AuthStatus.UNKNOWN) {
        return <ProgressSpinner/>
    }

    return isAuthenticated === AuthStatus.AUTHENTICATED ? <Outlet/> :
        <Navigate to={LoginsRoute.url}/>;
};

export default PrivateRoute;
