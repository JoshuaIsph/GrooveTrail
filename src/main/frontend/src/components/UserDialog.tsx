/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import React from 'react';
import UserForm from './UserForm';
import {UserxCreateDTO} from "../generated-skeleton-api";
import { InputMaskChangeEvent } from 'primereact/inputmask';
import { CheckboxChangeEvent } from 'primereact/checkbox';
import { Button } from 'primereact/button';
import { Dialog } from 'primereact/dialog';


interface UserDialogProps {
    visible: boolean;
    user: UserxCreateDTO | null;
    isNewUser: boolean;
    onHide: () => void;
    onSubmit: () => void;
    onInputChange: (event: React.ChangeEvent<HTMLInputElement> | InputMaskChangeEvent) => void;
    onRolesChange: (event: { value: string[] }) => void;
    onUserEnabledChange: (event: CheckboxChangeEvent) => void;
}

/**
 * Dialog for creating or editing a user.
 * @param visible whether the dialog is visible
 * @param user the user to be edited
 * @param isNewUser whether the user is new
 * @param onHide callback when the dialog is hidden
 * @param onSubmit callback when the user is submitted
 * @param onInputChange callback when the input changes
 * @param onRolesChange callback when the roles change
 * @param onUserEnabledChange callback when the user is enabled or disabled
 */
const UserDialog: React.FC<UserDialogProps> = ({
                                                   visible,
                                                   user,
                                                   isNewUser,
                                                   onHide,
                                                   onSubmit,
                                                   onInputChange,
                                                   onRolesChange,
                                                   onUserEnabledChange
                                               }) => {

    /**
     * Renders the footer of the dialog.
     */
    const renderFooter = () => (
        <div>
            <Button label="Cancel" icon="pi pi-times" onClick={onHide} className="p-button-text"/>
            <Button label={isNewUser ? "Create" : "Save"} icon="pi pi-check" onClick={onSubmit}
                    autoFocus/>
        </div>
    );

    return (
        <Dialog
            header={isNewUser ? "Create New User" : "Edit User"}
            visible={visible}
            style={{width: '50vw'}}
            onHide={onHide}
            footer={renderFooter}
        >
            {user && (
                <UserForm
                    user={user}
                    isNewUser={isNewUser}
                    onInputChange={onInputChange}
                    onRolesChange={onRolesChange}
                    onUserEnabledChange={onUserEnabledChange}
                />
            )}
        </Dialog>
    );
};

export default UserDialog;
