import { Header, PlaybackPage, PlaylistPage } from '@/components';
import TimedPlaybacksPage from '@/components/modeConfig/TimedPlaybacksPage';
import { NotificationsPage } from '@/components/notifications/NotificationsPage';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { useUser } from '@/Contexts';

export function DashboardPage() {
	const { getCurrentUser, isNetAdmin, isSysAdmin } = useUser();
	const user = getCurrentUser();

	return (
		<div className="min-h-screen bg-background">
			<Header
				user={user}
				isNetAdmin={isNetAdmin()}
				isSysAdmin={isSysAdmin()}
			/>

			<main className="container mx-auto px-4 py-6 sm:px-6 lg:px-8">
				<Tabs
					defaultValue="playlists"
					className="w-full"
				>
					<TabsList className="mb-4 w-full max-md:h-fit max-md:overflow-scroll max-md:py-2">
						<TabsTrigger
							className="flex items-center gap-2 max-md:h-10 max-md:p-4"
							value="playlists"
						>
							Playlists
						</TabsTrigger>
						<TabsTrigger
							className="flex items-center gap-2 max-md:h-10 max-md:p-4"
							value="playback"
						>
							Playback
						</TabsTrigger>
						<TabsTrigger
							className="flex items-center gap-2 max-md:h-10 max-md:p-4"
							value="timedPlayback"
						>
							Timed Playbacks
						</TabsTrigger>
						<TabsTrigger
							className="flex items-center gap-2 max-md:h-10 max-md:p-4"
							value="notifications"
						>
							Notifications
						</TabsTrigger>
					</TabsList>

					<TabsContent value="playlists">
						<PlaylistPage />
					</TabsContent>

					<TabsContent value="playback">
						<PlaybackPage />
					</TabsContent>

					<TabsContent value="timedPlayback">
						<TimedPlaybacksPage />
					</TabsContent>

					<TabsContent value="notifications">
						<NotificationsPage />
					</TabsContent>
				</Tabs>
			</main>
		</div>
	);
}
