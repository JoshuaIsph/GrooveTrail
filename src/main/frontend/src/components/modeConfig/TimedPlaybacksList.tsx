'use client';

import {
	Button,
	Card,
	CardContent,
	Table,
	TableBody,
	TableCell,
	TableHead,
	TableHeader,
	TableRow,
} from '@/components/ui';
import { TimedPlaybackCreateDTO, TimedPlaybackDTO } from '@/generated-skeleton-api';
import { PenLine, Plus, Trash2 } from 'lucide-react';
import { useState } from 'react';
import { TimedPlaybackDeleteDialog } from './TimedPlaybackDeleteDialog';
import { TimedPlaybackDialog } from './TimedPlaybackDialog';

type TTimedPlaybackListProps = {
	timedPlaybacks: TimedPlaybackDTO[];
	onAddTimedPlayback: (t: TimedPlaybackCreateDTO) => Promise<void>;
	onUpdateTimedPlayback: (t: TimedPlaybackDTO) => Promise<void>;
	onDeleteTimedPlayback: (id: number) => Promise<void>;
};

export function TimedPlaybacksList({
	timedPlaybacks,
	onAddTimedPlayback,
	onUpdateTimedPlayback,
	onDeleteTimedPlayback,
}: TTimedPlaybackListProps) {
	const [showAdd, setShowAdd] = useState(false);
	const [showEdit, setShowEdit] = useState(false);
	const [showDelete, setShowDelete] = useState(false);
	const [selected, setSelected] = useState<TimedPlaybackDTO | null>(null);
	const [isLoading, setIsLoading] = useState(false);

	const handleAdd = async (data: TimedPlaybackCreateDTO) => {
		console.log('Adding timed playback:', data);
		setIsLoading(true);
		try {
			await onAddTimedPlayback(data);
			setShowAdd(false);
		} catch (error) {
			console.error('Error adding building:', error);
		} finally {
			setIsLoading(false);
		}
	};

	const handleUpdate = async (data: TimedPlaybackDTO) => {
		setIsLoading(true);
		try {
			await onUpdateTimedPlayback(data);
			setShowEdit(false);
		} catch (error) {
			console.error('Error updating building:', error);
		} finally {
			setIsLoading(false);
		}
	};

	const handleDelete = async () => {
		if (!selected?.id) return;
		setIsLoading(true);
		try {
			await onDeleteTimedPlayback(selected.id);
			setShowDelete(false);
		} catch (error) {
			console.error('Error deleting timed playback:', error);
		} finally {
			setIsLoading(false);
		}
	};

	return (
		<>
			<div className="mb-4">
				<Button
					className="max-md:w-full"
					onClick={() => setShowAdd(true)}
				>
					<Plus /> Add Timed Playback
				</Button>
			</div>

			<div className="space-y-4 md:hidden">
				{timedPlaybacks.map((tp) => (
					<Card
						key={tp.id}
						className="overflow-hidden"
					>
						<CardContent>
							<div className="flex items-start justify-between">
								<div className="space-y-1">
									<h3 className="font-medium">{tp.name}</h3>
									<p className="text-sm text-muted-foreground">
										{(tp.startTime as string).substring(0, 5)} – {(tp.endTime as string).substring(0, 5)}
									</p>
									<p className="text-xs text-muted-foreground">Playlist ID: {tp.playlistId}</p>
								</div>
								<div className="flex flex-col space-y-2">
									<Button
										size="sm"
										variant="outline"
										onClick={() => {
											setSelected(tp);
											setShowEdit(true);
										}}
									>
										<PenLine />
									</Button>
									<Button
										size="sm"
										variant="destructive"
										onClick={() => {
											setSelected(tp);
											setShowDelete(true);
										}}
									>
										<Trash2 />
									</Button>
								</div>
							</div>
						</CardContent>
					</Card>
				))}
			</div>

			<div className="hidden overflow-x-auto rounded-md border md:block">
				<Table className="min-w-[500px]">
					<TableHeader>
						<TableRow>
							<TableHead>Name</TableHead>
							<TableHead>Start – End</TableHead>
							<TableHead>Playlist ID</TableHead>
							<TableHead className="text-right">Actions</TableHead>
						</TableRow>
					</TableHeader>
					<TableBody>
						{timedPlaybacks.map((tp) => (
							<TableRow key={tp.id}>
								<TableCell>{tp.name}</TableCell>
								<TableCell>
									{(tp.startTime as string).substring(0, 5)} – {(tp.endTime as string).substring(0, 5)}
								</TableCell>
								<TableCell>{tp.playlistId}</TableCell>
								<TableCell className="flex justify-end space-x-2">
									<Button
										size="sm"
										variant="outline"
										onClick={() => {
											setSelected(tp);
											setShowEdit(true);
										}}
									>
										<PenLine />
									</Button>
									<Button
										size="sm"
										variant="destructive"
										onClick={() => {
											setSelected(tp);
											setShowDelete(true);
										}}
									>
										<Trash2 />
									</Button>
								</TableCell>
							</TableRow>
						))}
					</TableBody>
				</Table>
			</div>

			<TimedPlaybackDialog
				isOpen={showAdd}
				timedPlayback={null}
				isNew
				onClose={() => setShowAdd(false)}
				onSubmit={handleAdd}
				isLoading={isLoading}
			/>
			<TimedPlaybackDialog
				isOpen={showEdit}
				timedPlayback={selected}
				isNew={false}
				onClose={() => setShowEdit(false)}
				onSubmit={handleUpdate}
				isLoading={isLoading}
			/>
			<TimedPlaybackDeleteDialog
				isOpen={showDelete}
				timedPlayback={selected}
				onClose={() => setShowDelete(false)}
				onDelete={handleDelete}
				isLoading={isLoading}
			/>
		</>
	);
}
