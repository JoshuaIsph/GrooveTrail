'use client';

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
import { TimedPlaybackDTO } from '@/generated-skeleton-api';
import { Trash2, X } from 'lucide-react';

type TTimedPlaybackDeleteProps = {
	timedPlayback: TimedPlaybackDTO | null;
	isOpen: boolean;
	onClose: () => void;
	onDelete: () => Promise<void>;
	isLoading?: boolean;
};

export function TimedPlaybackDeleteDialog({
	timedPlayback,
	isOpen,
	onClose,
	onDelete,
	isLoading = false,
}: TTimedPlaybackDeleteProps) {
	return (
		<AlertDialog
			open={isOpen}
			onOpenChange={onClose}
		>
			<AlertDialogContent>
				<AlertDialogHeader>
					<AlertDialogTitle>Delete Timed Playback?</AlertDialogTitle>
					<AlertDialogDescription>This will remove “{timedPlayback?.name}” permanently.</AlertDialogDescription>
				</AlertDialogHeader>
				<AlertDialogFooter>
					<AlertDialogCancel>
						<X /> Cancel
					</AlertDialogCancel>
					<AlertDialogAction
						className="bg-destructive text-destructive-foreground"
						onClick={() => void onDelete()}
						disabled={isLoading}
					>
						<Trash2 /> {isLoading ? 'Deleting...' : 'Delete'}
					</AlertDialogAction>
				</AlertDialogFooter>
			</AlertDialogContent>
		</AlertDialog>
	);
}
