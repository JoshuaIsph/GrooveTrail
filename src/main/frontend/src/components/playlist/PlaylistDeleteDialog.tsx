import {
	AlertDialog,
	AlertDialogAction,
	AlertDialogCancel,
	AlertDialogContent,
	AlertDialogDescription,
	AlertDialogFooter,
	AlertDialogHeader,
	AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { PlaylistDTO } from '@/generated-skeleton-api';
import { Trash2, X } from 'lucide-react';

type TDeleteConfirmationModalProps = {
	playlist: PlaylistDTO;
	isOpen: boolean;
	onClose: () => void;
	deleteAction: () => Promise<void>;
};

export default function PlaylistDeleteDialog({
	playlist,
	isOpen,
	onClose,
	deleteAction,
}: TDeleteConfirmationModalProps) {
	return (
		<AlertDialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<AlertDialogContent>
				<AlertDialogHeader>
					<AlertDialogTitle>Are you sure?</AlertDialogTitle>
					<AlertDialogDescription>
						This will permanently delete the playlist &quot;{playlist.name}&quot; and cannot be undone.
					</AlertDialogDescription>
				</AlertDialogHeader>
				<AlertDialogFooter>
					<AlertDialogCancel>
						<X /> Cancel
					</AlertDialogCancel>
					<AlertDialogAction
						onClick={() => {
							void deleteAction();
						}}
						className="bg-destructive text-destructive-foreground"
					>
						<Trash2 />
						Delete
					</AlertDialogAction>
				</AlertDialogFooter>
			</AlertDialogContent>
		</AlertDialog>
	);
}
