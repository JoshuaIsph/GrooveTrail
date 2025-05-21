'use client';

import {
	Button,
	Dialog,
	DialogContent,
	DialogDescription,
	DialogFooter,
	DialogHeader,
	DialogTitle,
} from '@/components/ui';
import type { RoomDTO } from '@/generated-skeleton-api';
import { Trash2, X } from 'lucide-react';
import type React from 'react';

type TRoomDeleteDialogProps = {
	isOpen: boolean;
	onClose: () => void;
	onDelete: () => Promise<void>;
	room: RoomDTO | null;
	isLoading?: boolean;
};

export const RoomDeleteDialog: React.FC<TRoomDeleteDialogProps> = ({
	isOpen,
	onClose,
	onDelete,
	room,
	isLoading = false,
}) => {
	return (
		<Dialog
			open={isOpen}
			onOpenChange={(isOpen) => !isOpen && onClose()}
		>
			<DialogContent>
				<DialogHeader>
					<DialogTitle>Delete Room</DialogTitle>
					<DialogDescription>This action cannot be undone. This will permanently delete the room.</DialogDescription>
				</DialogHeader>

				<div>
					Are you sure you want to <span className="font-semibold">permanently delete</span> room{' '}
					<span className="font-medium">#{room?.id}</span>?
				</div>

				<DialogFooter>
					<Button
						onClick={onClose}
						variant="outline"
					>
						<X className="mr-2 h-4 w-4" />
						Cancel
					</Button>
					<Button
						onClick={() => void onDelete()}
						autoFocus
						variant="destructive"
						disabled={isLoading}
					>
						<Trash2 className="mr-2 h-4 w-4" />
						{isLoading ? 'Deleting...' : 'Delete'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
};
