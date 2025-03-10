import React from "react";
import {useUser} from "../Contexts/AuthenticatedUserContext";
import "../styles/Footer.css"
import {rolesBodyTemplate} from "./rolesBodyTemplate";


export const FooterComponent: React.FC = () => {

    // get user context
    const {getCurrentUser} = useUser();

    // get current user
    const currentUser = getCurrentUser();

    return <footer>
        <span>Logged in as: {currentUser?.firstName} {currentUser?.lastName} ({currentUser?.username})</span>
        <span>Roles:&ensp; {rolesBodyTemplate(currentUser)}</span>
    </footer>;
};
