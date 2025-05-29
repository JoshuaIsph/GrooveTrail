'use client';

import { Button, Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui';
import type { BuildingDTO } from '@/generated-skeleton-api';
import { Trash2, X } from 'lucide-react';
import type React from 'react';

type TBuildingDeleteDialogProps = {
	isOpen: boolean;
	onClose: () => void;
	onDelete: () => Promise<void>;
	building: BuildingDTO | null;
	isLoading?: boolean;
};

export const BuildingDeleteDialog: React.FC<TBuildingDeleteDialogProps> = ({
	isOpen,
	onClose,
	onDelete,
	building,
	isLoading = false,
}) => {
	return (
		<Dialog
			open={isOpen}
			onOpenChange={(isOpen) => !isOpen && onClose()}
		>
			<DialogContent>
				<DialogHeader>
					<DialogTitle>Delete Building</DialogTitle>
				</DialogHeader>

				<div>
					Are you sure you want to <span className="font-semibold">permanently delete</span> the building at{' '}
					<span className="font-medium">{building?.address}</span>?
				</div>

				<DialogFooter>
					<Button
						onClick={onClose}
						variant="outline"
					>
						<X />
						Cancel
					</Button>
					<Button
						onClick={() => void onDelete()}
						autoFocus
						variant="destructive"
						disabled={isLoading}
					>
						<Trash2 />
						{isLoading ? 'Deleting...' : 'Delete'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
};
