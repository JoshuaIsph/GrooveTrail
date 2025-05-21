'use client';

import {
	Button,
	Dialog,
	DialogClose,
	DialogContent,
	DialogDescription,
	DialogFooter,
	DialogHeader,
	DialogTitle,
	Input,
	Label,
	Select,
	SelectContent,
	SelectItem,
	SelectTrigger,
	SelectValue,
} from '@/components/ui';
import type { TimedPlaybackDTO } from '@/generated-skeleton-api';
import { formatLocalTime, parseLocalTime } from '@/lib';
import { Check, X } from 'lucide-react';
import type React from 'react';
import { useEffect, useState } from 'react';

type TTimedPlaybackDialogProps = {
	visible: boolean;
	playback: TimedPlaybackDTO | null;
	isNewPlayback: boolean;
	onHide: () => void;
	onSubmit: (playback: TimedPlaybackDTO) => void;
};

export const TimedPlaybackDialog: React.FC<TTimedPlaybackDialogProps> = ({
	visible,
	playback,
	isNewPlayback,
	onHide,
	onSubmit,
}) => {
	const playlists = [
		{ id: 1, name: 'Morning Playlist' },
		{ id: 2, name: 'Afternoon Playlist' },
		{ id: 3, name: 'Evening Playlist' },
	];

	const [formData, setFormData] = useState<TimedPlaybackDTO>({
		id: undefined,
		name: '',
		startTime: undefined,
		endTime: undefined,
		playlistId: undefined,
	});

	// Update local form state when dialog opens with new playback
	useEffect(() => {
		if (playback) {
			setFormData(playback);
		} else {
			setFormData({
				id: undefined,
				name: '',
				startTime: undefined,
				endTime: undefined,
				playlistId: undefined,
			});
		}
	}, [playback]);

	const handleSubmit = (e: React.FormEvent) => {
		e.preventDefault();
		onSubmit(formData);
	};

	const handleTimeChange = (field: 'startTime' | 'endTime', value: string) => {
		setFormData({
			...formData,
			[field]: parseLocalTime(value),
		});
	};

	return (
		<Dialog
			open={visible}
			onOpenChange={(isOpen) => !isOpen && onHide()}
		>
			<DialogContent className="sm:max-w-[500px]">
				<DialogHeader>
					<DialogTitle>{isNewPlayback ? 'Add Timed Playback' : 'Edit Timed Playback'}</DialogTitle>
					<DialogDescription>Schedule a playlist to play during specific hours</DialogDescription>
				</DialogHeader>

				<form
					id="playback-form"
					onSubmit={handleSubmit}
					className="space-y-4"
				>
					<div className="space-y-2">
						<Label
							htmlFor="name"
							className="block font-bold"
						>
							Name
						</Label>
						<Input
							id="name"
							placeholder="Enter playback name"
							value={formData.name ?? ''}
							onChange={(e) => setFormData({ ...formData, name: e.target.value })}
							required
						/>
					</div>

					<div className="grid grid-cols-2 gap-4">
						<div className="space-y-2">
							<Label htmlFor="start-time">Start Time</Label>
							<Input
								id="start-time"
								type="time"
								value={formatLocalTime(formData.startTime)}
								onChange={(e) => handleTimeChange('startTime', e.target.value)}
							/>
						</div>
						<div className="space-y-2">
							<Label htmlFor="end-time">End Time</Label>
							<Input
								id="end-time"
								type="time"
								value={formatLocalTime(formData.endTime)}
								onChange={(e) => handleTimeChange('endTime', e.target.value)}
							/>
						</div>
					</div>

					<div className="space-y-2">
						<Label
							htmlFor="playlist"
							className="block font-bold"
						>
							Playlist
						</Label>
						<Select
							value={formData.playlistId?.toString()}
							onValueChange={(value) => setFormData({ ...formData, playlistId: Number.parseInt(value) })}
						>
							<SelectTrigger id="playlist">
								<SelectValue placeholder="Select a playlist" />
							</SelectTrigger>
							<SelectContent>
								{playlists.map((playlist) => (
									<SelectItem
										key={playlist.id}
										value={playlist.id.toString()}
									>
										{playlist.name}
									</SelectItem>
								))}
							</SelectContent>
						</Select>
					</div>
				</form>

				<DialogFooter>
					<DialogClose asChild>
						<Button
							type="button"
							variant="outline"
						>
							<X className="mr-2 h-4 w-4" />
							Cancel
						</Button>
					</DialogClose>
					<Button
						form="playback-form"
						type="submit"
					>
						<Check className="mr-2 h-4 w-4" />
						{isNewPlayback ? 'Add' : 'Save'}
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
};
