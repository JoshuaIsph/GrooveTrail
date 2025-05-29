'use client';

import { Button, Dialog, DialogClose, DialogContent, DialogFooter, DialogHeader, DialogTitle } from '@/components/ui';
import { TimedPlaybackControllerApi, TimedPlaybackDTO } from '@/generated-skeleton-api';
import { Check, X } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';

type TTimedPlaybackPickerDialogProps = {
	isOpen: boolean;
	onClose: () => void;
	onSelect: (tp: TimedPlaybackDTO) => void;
	netId: number;
	existingIds: number[];
};

export function TimedPlaybackPickerDialog({
	isOpen,
	onClose,
	onSelect,
	netId,
	existingIds,
}: TTimedPlaybackPickerDialogProps) {
	const api = useMemo(() => new TimedPlaybackControllerApi(), []);
	const [all, setAll] = useState<TimedPlaybackDTO[]>([]);
	const [loading, setLoading] = useState(false);

	useEffect(() => {
		if (!isOpen) return;
		setLoading(true);
		api
			.getUnassignedTimedPlaybacksByNet({ netId: netId })
			.then((res) => setAll(res.data))
			.catch(console.error)
			.finally(() => setLoading(false));
	}, [isOpen, api, netId]);

	return (
		<Dialog
			open={isOpen}
			onOpenChange={(o) => !o && onClose()}
		>
			<DialogContent className="sm:max-w-lg">
				<DialogHeader>
					<DialogTitle>Select Timed Playback</DialogTitle>
				</DialogHeader>

				{loading ? (
					<div className="py-8 text-center text-muted-foreground">Loading…</div>
				) : all.length === 0 ? (
					<div className="py-8 text-center text-muted-foreground">No timed playback available</div>
				) : (
					<div className="max-h-[60vh] divide-y overflow-y-auto">
						{all.map((tp) => {
							const id = tp.id!;
							const already = existingIds.includes(id);
							return (
								<div
									key={id}
									className="flex items-center justify-between px-4 py-2 hover:bg-muted"
								>
									<div>
										<div className="font-medium">{tp.name}</div>
										<div className="text-sm text-muted-foreground">
											{(tp.startTime as string).substring(0, 5)} – {(tp.endTime as string).substring(0, 5)}
										</div>
									</div>
									<Button
										type="button"
										size="icon"
										variant={already ? 'outline' : 'default'}
										disabled={already}
										onClick={() => onSelect(tp)}
									>
										<Check className="h-4 w-4" />
									</Button>
								</div>
							);
						})}
					</div>
				)}

				<DialogFooter>
					<DialogClose asChild>
						<Button
							type="button"
							variant="outline"
						>
							<X /> Close
						</Button>
					</DialogClose>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
