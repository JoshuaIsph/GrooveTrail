'use client';

import {
	Button,
	Dialog,
	DialogClose,
	DialogContent,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Input,
	Label,
} from '@/components/ui';
import { LocalTime, PlaylistDTO, TimedPlaybackCreateDTO, TimedPlaybackDTO } from '@/generated-skeleton-api';
import { formatLocalTime, parseLocalTime } from '@/lib';
import { Check, X } from 'lucide-react';
import { useCallback, useEffect, useState } from 'react';
import { PlaylistAddToEntity } from '../playlist';

type TTimedPlaybackDialogProps = {
	isOpen: boolean;
	timedPlayback: TimedPlaybackDTO | null;
	isNew: boolean;
	onClose: () => void;
	onSubmit: (dto: TimedPlaybackCreateDTO | TimedPlaybackDTO) => Promise<void>;
	isLoading?: boolean;
};

export function TimedPlaybackDialog({
	isOpen,
	timedPlayback,
	isNew,
	onClose,
	onSubmit,
	isLoading = false,
}: TTimedPlaybackDialogProps) {
	const [form, setForm] = useState<TimedPlaybackCreateDTO>({
		name: '',
		startTime: undefined,
		endTime: undefined,
		playlistId: undefined,
	});

	useEffect(() => {
		if (timedPlayback && !isNew) {
			setForm({
				name: timedPlayback.name ?? '',
				startTime: timedPlayback.startTime as string,
				endTime: timedPlayback.endTime as string,
				playlistId: timedPlayback.playlistId,
			});
		} else {
			setForm({
				name: '',
				startTime: undefined,
				endTime: undefined,
				playlistId: undefined,
			});
		}
	}, [timedPlayback, isNew]);

	const handleChange = (field: keyof TimedPlaybackCreateDTO) => (e: React.ChangeEvent<HTMLInputElement>) => {
		let value: string | number | LocalTime | undefined = e.target.value;

		if (field === 'playlistId') {
			value = e.target.value === '' ? undefined : Number(e.target.value);
		} else if (field === 'startTime' || field === 'endTime') {
			value = e.target.value ? parseLocalTime(e.target.value) : undefined;
		}

		setForm((f) => ({
			...f,
			[field]: value,
		}));
	};

	const handleSubmit = async () => {
		try {
			if (isNew) {
				await onSubmit(form);
			} else if (timedPlayback) {
				await onSubmit({
					...timedPlayback,
					...form,
					startTime: form.startTime as LocalTime,
					endTime: form.endTime as LocalTime,
				});
			}
			onClose();
		} catch (e) {
			console.error(e);
		}
	};

	const isFormValid =
		form.name?.trim() !== '' &&
		form.startTime !== undefined &&
		form.endTime !== undefined &&
		form.playlistId !== undefined;

	const addPlaylist = useCallback((id: number) => {
		setForm((f) => ({ ...f, playlistId: id }));
	}, []);

	const removePlaylist = useCallback((id: number) => {
		setForm((f) => (f.playlistId === id ? { ...f, playlistId: undefined } : f));
	}, []);

	const setDefaultPlaylist = useCallback((pl: PlaylistDTO | null) => {
		setForm((f) => ({ ...f, playlistId: pl?.id }));
	}, []);

	return (
		<Dialog
			open={isOpen}
			onOpenChange={(open) => !open && onClose()}
		>
			<DialogContent className="sm:max-w-[500px]">
				<DialogHeader>
					<DialogTitle>{isNew ? 'Create' : 'Edit'} Timed Playback</DialogTitle>
				</DialogHeader>

				<div className="space-y-4">
					<div className="space-y-1">
						<Label htmlFor="tp-name">Name</Label>
						<Input
							id="tp-name"
							value={form.name}
							onChange={handleChange('name')}
						/>
					</div>
					<div className="space-y-1">
						<Label htmlFor="tp-start">Start Time</Label>
						<Input
							id="tp-start"
							type="time"
							value={typeof form.startTime === 'string' ? form.startTime : formatLocalTime(form.startTime)}
							onChange={handleChange('startTime')}
						/>
					</div>
					<div className="space-y-1">
						<Label htmlFor="tp-end">End Time</Label>
						<Input
							id="tp-end"
							type="time"
							value={typeof form.endTime === 'string' ? form.endTime : formatLocalTime(form.endTime)}
							onChange={handleChange('endTime')}
						/>
					</div>

					<PlaylistAddToEntity
						selectedPlaylistId={form.playlistId}
						addPlaylistAction={addPlaylist}
						removePlaylistAction={removePlaylist}
						setDefaultPlaylist={setDefaultPlaylist}
					/>
				</div>

				<DialogFooter>
					<DialogClose asChild>
						<Button variant="outline">
							<X /> Cancel
						</Button>
					</DialogClose>
					<Button
						onClick={() => void handleSubmit()}
						disabled={isLoading || !isFormValid}
					>
						<Check /> {isNew ? (isLoading ? 'Creating...' : 'Create') : isLoading ? 'Saving...' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
