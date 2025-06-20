import { LocalTime, PlaylistDTOStateEnum } from '@/generated-skeleton-api';
import { clsx, type ClassValue } from 'clsx';
import { twMerge } from 'tailwind-merge';

export function cn(...inputs: ClassValue[]) {
	return twMerge(clsx(inputs));
}

export const formatLocalTime = (time: LocalTime | undefined): string => {
	if (!time || typeof time !== 'object' || typeof time.hour !== 'number' || typeof time.minute !== 'number') {
		return '';
	}

	const pad = (n: number) => String(n).padStart(2, '0');
	return `${pad(time.hour)}:${pad(time.minute)}`;
};

export const parseLocalTime = (timeStr: string | undefined): LocalTime => {
	if (!timeStr) {
		return { hour: 0, minute: 0, second: 0, nano: 0 };
	}
	const [hourStr, minuteStr] = timeStr.split(':');
	const hour = Number(hourStr);
	const minute = Number(minuteStr);

	return {
		hour: isNaN(hour) ? 0 : hour,
		minute: isNaN(minute) ? 0 : minute,
		second: 0,
		nano: 0,
	};
};

export const stateColorMap: Record<PlaylistDTOStateEnum, string> = {
	DRAFT: 'bg-gray-400',
	PRIVATE: 'bg-yellow-500',
	PUBLIC: 'bg-green-500',
};

export function formatDuration(seconds?: number) {
	if (seconds == null || isNaN(seconds)) return '--:--';
	const minutes = Math.floor(seconds / 60);
	const secs = Math.floor(seconds % 60);
	return `${minutes}:${secs < 10 ? '0' : ''}${secs}`;
}

export function isStartTimeValid(start?: LocalTime | string, end?: LocalTime | string): boolean {
	if (!start || !end) return false;

	if (typeof start === 'string') {
		start = parseLocalTime(start);
	}
	if (typeof end === 'string') {
		end = parseLocalTime(end);
	}

	const startHour = start.hour ?? 0;
	const startMinute = start.minute ?? 0;
	const endHour = end.hour ?? 0;
	const endMinute = end.minute ?? 0;

	const startMinutes = startHour * 60 + startMinute;
	const endMinutes = endHour * 60 + endMinute;

	return endMinutes - startMinutes >= 5;
}
