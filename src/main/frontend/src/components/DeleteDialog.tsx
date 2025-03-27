/**
 * This code is part of the skeleton project provided for students of the course "Software
 * Architecture" offered by Innsbruck University.
 */
import { Button, Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from '@/components';
import { DialogDescription } from '@radix-ui/react-dialog';
import { Trash2, X } from 'lucide-react';
import React from 'react';
import { UserxDTO } from '../generated-skeleton-api';

type TDeleteDialogProps = {
	visible: boolean;
	onHide: () => void;
	onDelete: () => void;
	user: UserxDTO | null;
};

/**
 * Dialog for deleting a user.
 *
 * @param visible whether the dialog is visible
 * @param onHide callback when the dialog is hidden
 * @param onDelete callback when the user is deleted
 * @param user the user to be deleted
 *
 * @returns the delete dialog
 */
const DeleteDialog: React.FC<TDeleteDialogProps> = ({ visible, onHide, onDelete, user }) => {
	/**
	 * Renders the contents of the delete dialog.
	 */
	const renderDeleteDialogContents = () => {
		return (
			<div>
				<h2>
					{user?.firstName} {user?.lastName}
				</h2>
				<h5>
					<span className="p-text-secondary">{user?.username}</span>
				</h5>
				<p>Are you sure you want to delete this user?</p>
			</div>
		);
	};

	return (
		<Dialog
			open={visible}
			onOpenChange={(isOpen) => !isOpen && onHide()}
		>
			<DialogContent>
				<DialogHeader>
					<DialogTitle>Delete User</DialogTitle>
					<DialogDescription>This action cannot be undone. This will permanently delete the user.</DialogDescription>
				</DialogHeader>
				{renderDeleteDialogContents()}
				<DialogFooter>
					<Button
						onClick={onHide}
						className="p-button-text"
					>
						<X />
						Cancel
					</Button>
					<Button
						onClick={onDelete}
						autoFocus
					>
						<Trash2 />
						Delete
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
};

export default DeleteDialog;
