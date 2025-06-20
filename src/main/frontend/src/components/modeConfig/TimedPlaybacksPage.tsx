'use client';

import {
	NetControllerApi,
	NetDTO,
	TimedPlaybackControllerApi,
	TimedPlaybackCreateDTO,
	TimedPlaybackDTO,
} from '@/generated-skeleton-api';
import { isStartTimeValid } from '@/lib';
import { registerRefetchHandler } from '@/utilities';
import { Network } from 'lucide-react';
import { useCallback, useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { TimedPlaybacksList } from './TimedPlaybacksList';

export default function TimedPlaybacksPage() {
	const netApi = useMemo(() => new NetControllerApi(), []);
	const timedPlaybackControllerApi = useMemo(() => new TimedPlaybackControllerApi(), []);

	const [nets, setNets] = useState<NetDTO[]>([]);
	const [timedPlaybacksByNet, setTimedPlaybacksByNet] = useState<Record<number, TimedPlaybackDTO[]>>({});

	const fetchNets = useCallback(async () => {
		try {
			const netsRes = await netApi.getAllNets();
			setNets(netsRes.data);
		} catch (error) {
			console.error('Error fetching nets:', error);
			toast.error('Error loading networks');
		}
	}, [netApi]);

	const fetchTimedPlaybacksForNet = useCallback(
		async (netId: number) => {
			try {
				const res = await timedPlaybackControllerApi.getTimedPlaybackByNet({ netId });
				setTimedPlaybacksByNet((prev) => ({ ...prev, [netId]: res.data }));
			} catch (error) {
				console.error(`Error fetching playbacks for net ${netId}`, error);
				toast.error(`Error loading playbacks for net ${netId}`);
			}
		},
		[timedPlaybackControllerApi]
	);

	useEffect(() => {
		void fetchNets();
	}, [fetchNets]);

	useEffect(() => {
		nets.forEach((net) => {
			void fetchTimedPlaybacksForNet(net.id!);
		});
	}, [nets, fetchTimedPlaybacksForNet]);

	useEffect(() => {
		const unregisterTP = registerRefetchHandler('TIMED_PLAYBACK', () => {
			nets.forEach((net) => {
				void fetchTimedPlaybacksForNet(net.id!);
			});
		});

		const unregisterNets = registerRefetchHandler('NET', () => {
			void fetchNets();
			nets.forEach((net) => {
				void fetchTimedPlaybacksForNet(net.id!);
			});
		});

		return () => {
			unregisterTP();
			unregisterNets();
		};
	}, [nets, fetchTimedPlaybacksForNet, fetchNets]);

	const handleAddTimedPlayback = async (netId: number, tp: TimedPlaybackCreateDTO) => {
		try {
			if (!isStartTimeValid(tp.startTime, tp.endTime)) {
				toast.error('Start time must be at least 5 minutes before end time');
				return;
			}

			const res = await timedPlaybackControllerApi.createTimedPlayback({
				timedPlaybackCreateDTO: { ...tp, netId },
			});
			setTimedPlaybacksByNet((prev) => ({
				...prev,
				[netId]: [...(prev[netId] || []), res.data],
			}));
			toast.success('Timed playback added');
		} catch (error) {
			console.error('Error adding timed playback:', error);
			toast.error('Failed to add timed playback');
		}
	};

	const handleUpdateTimedPlayback = async (netId: number, tp: TimedPlaybackDTO) => {
		try {
			if (!isStartTimeValid(tp.startTime, tp.endTime)) {
				toast.error('Start time must be at least 5 minutes before end time');
				return;
			}

			const res = await timedPlaybackControllerApi.updateTimedPlayback({
				id: tp.id!,
				timedPlaybackDTO: tp,
			});
			setTimedPlaybacksByNet((prev) => ({
				...prev,
				[netId]: prev[netId].map((item) => (item.id === res.data.id ? res.data : item)),
			}));
			toast.success('Timed playback updated');
		} catch (error) {
			console.error('Error updating timed playback:', error);
			toast.error('Failed to update timed playback');
		}
	};

	const handleDeleteTimedPlayback = async (netId: number, id: number) => {
		try {
			await timedPlaybackControllerApi.deleteTimedPlayback({ id });
			setTimedPlaybacksByNet((prev) => ({
				...prev,
				[netId]: prev[netId].filter((tp) => tp.id !== id),
			}));
			toast.success('Timed playback deleted');
		} catch (error) {
			console.error('Error deleting timed playback:', error);
			toast.error('Failed to delete timed playback');
		}
	};

	return (
		<div className="space-y-10">
			{nets.length === 0 ? (
				<p className="text-center text-muted-foreground">No networks available</p>
			) : (
				nets.map((net) => (
					<div
						key={net.id}
						className="space-y-4"
					>
						<h2 className="flex flex-row items-center gap-2 text-lg font-semibold">
							{' '}
							<Network /> {net.name}
						</h2>
						<TimedPlaybacksList
							timedPlaybacks={timedPlaybacksByNet[net.id!] || []}
							onAddTimedPlayback={(tp) => handleAddTimedPlayback(net.id!, tp)}
							onUpdateTimedPlayback={(tp) => handleUpdateTimedPlayback(net.id!, tp)}
							onDeleteTimedPlayback={(id) => handleDeleteTimedPlayback(net.id!, id)}
						/>
					</div>
				))
			)}
		</div>
	);
}
