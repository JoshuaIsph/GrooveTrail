import { SongResponseDTO } from '@/generated-skeleton-api';

export const formatDuration = (songs?: SongResponseDTO[]) => {
	if (!songs || songs.length === 0) return '0:00';
	const totalSeconds = songs.reduce((sum, song) => sum + (song.duration ?? 0), 0);
	const hours = Math.floor(totalSeconds / 3600);
	const minutes = Math.floor((totalSeconds % 3600) / 60);
	const seconds = totalSeconds % 60;

	if (hours > 0) {
		return `${hours}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
	}
	return `${minutes}:${seconds.toString().padStart(2, '0')}`;
};
