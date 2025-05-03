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
import { PlaylistResponseDTO } from '@/generated-skeleton-api';

type TDeleteConfirmationModalProps = {
	playlist: PlaylistResponseDTO;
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
					<AlertDialogCancel>Cancel</AlertDialogCancel>
					<AlertDialogAction
						onClick={() => {
							void deleteAction();
						}}
						className="bg-destructive text-destructive-foreground"
					>
						Delete
					</AlertDialogAction>
				</AlertDialogFooter>
			</AlertDialogContent>
		</AlertDialog>
	);
}
