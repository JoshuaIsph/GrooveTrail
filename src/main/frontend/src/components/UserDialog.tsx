/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */

import {
	Button,
	Dialog,
	DialogClose,
	DialogContent,
	DialogDescription,
	DialogFooter,
	DialogHeader,
	DialogTitle,
} from '@/components';
import { CheckedState } from '@radix-ui/react-checkbox';
import { Check, X } from 'lucide-react';
import React from 'react';
import { UserxCreateDTO } from '../generated-skeleton-api';
import UserForm from './UserForm';

type TUserDialogProps = {
	visible: boolean;
	user: UserxCreateDTO | null;
	isNewUser: boolean;
	onHide: () => void;
	onSubmit: () => void;
	onInputChange: (event: React.ChangeEvent<HTMLInputElement>) => void;
	onRolesChange: (event: { value: string[] }) => void;
	onUserEnabledChange: (checked: CheckedState, fieldName: string) => void;
};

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
const UserDialog: React.FC<TUserDialogProps> = ({
	visible,
	user,
	isNewUser,
	onHide,
	onSubmit,
	onInputChange,
	onRolesChange,
	onUserEnabledChange,
}) => {
	return (
		<Dialog
			open={visible}
			onOpenChange={(isOpen) => !isOpen && onHide()}
		>
			<DialogContent>
				<DialogHeader>
					<DialogTitle>{isNewUser ? 'Create New User' : 'Edit User'}</DialogTitle>
					<DialogDescription></DialogDescription>
				</DialogHeader>
				{user && (
					<UserForm
						user={user}
						isNewUser={isNewUser}
						onInputChange={onInputChange}
						onRolesChange={onRolesChange}
						onUserEnabledChange={onUserEnabledChange}
					/>
				)}
				<DialogFooter>
					<DialogClose asChild>
						<Button
							type="button"
							variant="secondary"
						>
							<X />
							Cancel
						</Button>
					</DialogClose>
					<Button
						onClick={onSubmit}
						autoFocus
						type="button"
						variant="secondary"
					>
						<Check />
						{isNewUser ? 'Create' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
};

export default UserDialog;
