'use client';

import { Progress } from '@/components/ui/progress';
import { SongDTO } from '@/generated-skeleton-api';
import { formatDuration } from '@/lib';
import { useEffect, useState } from 'react';

type TPlaybackStatusProps = {
	song: SongDTO;
	startTimeStamp?: string;
	stopTimeStamp?: string;
	isPlaying?: boolean;
};

export function PlaybackStatus({ song, startTimeStamp, stopTimeStamp, isPlaying = false }: TPlaybackStatusProps) {
	const [now, setNow] = useState(new Date());

	useEffect(() => {
		if (!isPlaying) return;

		const interval = setInterval(() => {
			setNow(new Date());
		}, 1000);

		return () => clearInterval(interval);
	}, [isPlaying]);

	const start = new Date(startTimeStamp ?? '');
	const stop = new Date(stopTimeStamp ?? '');
	const reference = isPlaying ? now : stop;
	const elapsed = Math.max(0, (reference.getTime() - start.getTime()) / 1000);

	const duration = song.duration ?? 0;
	const progress = Math.min(100, (elapsed / duration) * 100);

	return (
		<div className="mt-2 space-y-1">
			<div className="truncate text-sm font-medium">
				{song.title} – {song.artist}
			</div>
			<div className="flex items-center gap-2">
				<span className="w-10 text-xs tabular-nums text-muted-foreground">{formatDuration(elapsed)}</span>
				<Progress
					value={progress}
					className="flex-1"
				/>
				<span className="w-10 text-right text-xs tabular-nums text-muted-foreground">{formatDuration(duration)}</span>
			</div>
		</div>
	);
}
