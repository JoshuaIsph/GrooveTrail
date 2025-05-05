'use client';

import { Network, Settings, Shield, Users } from 'lucide-react';
import { type ReactNode, useState } from 'react';
import {
	Alert,
	AlertDescription,
	Card,
	CardContent,
	CardDescription,
	CardHeader,
	CardTitle,
	Tabs,
	TabsContent,
	TabsList,
	TabsTrigger,
} from '../ui';
import NetworkDetail from './NetworkDetails';
import NetworkList from './NetworkList';
import NetworkUsers from './NetworkUsers';

type TAdminLayoutProps = {
	children?: ReactNode;
};

export default function AdminLayout({ children }: TAdminLayoutProps) {
	const [activeTab, setActiveTab] = useState('networks');

	return (
		<div className="space-y-6">
			<div className="flex items-center gap-2">
				<Shield className="h-5 w-5 text-destructive" />
				<h1 className="text-2xl font-bold">System Administration</h1>
			</div>

			<Alert
				variant="destructive"
				className="bg-destructive/10 border-destructive/20"
			>
				<AlertDescription className="text-destructive">
					These settings are only visible to system administrators. Changes made here affect the entire system.
				</AlertDescription>
			</Alert>

			<Tabs
				value={activeTab}
				onValueChange={setActiveTab}
				className="w-full"
			>
				<TabsList className="mb-8 grid w-full grid-cols-3">
					<TabsTrigger value="networks">
						<Network className="mr-2 h-4 w-4" />
						Networks & Clusters
					</TabsTrigger>
					<TabsTrigger value="users">
						<Users className="mr-2 h-4 w-4" />
						User Management
					</TabsTrigger>
					<TabsTrigger value="settings">
						<Settings className="mr-2 h-4 w-4" />
						System Settings
					</TabsTrigger>
				</TabsList>

				<TabsContent value="networks">
					<NetworkManagement />
				</TabsContent>

				<TabsContent value="users">
					<UserManagement />
				</TabsContent>

				<TabsContent value="settings">
					<Card>
						<CardHeader>
							<CardTitle>System Settings</CardTitle>
							<CardDescription>Configure global system settings</CardDescription>
						</CardHeader>
						<CardContent>
							<p className="text-muted-foreground">System settings configuration will be implemented here.</p>
						</CardContent>
					</Card>
				</TabsContent>
			</Tabs>

			{children}
		</div>
	);
}

function NetworkManagement() {
	const [selectedNetwork, setSelectedNetwork] = useState<string | null>(null);

	return (
		<div className="grid gap-6 md:grid-cols-5">
			<Card className="md:col-span-2">
				<CardHeader>
					<CardTitle>Networks</CardTitle>
					<CardDescription>Manage audio networks</CardDescription>
				</CardHeader>
				<CardContent>
					<NetworkList
						onNetworkSelect={setSelectedNetwork}
						selectedNetwork={selectedNetwork}
					/>
				</CardContent>
			</Card>

			<Card className="md:col-span-3">
				<CardHeader>
					<CardTitle>Network Details</CardTitle>
					<CardDescription>
						{selectedNetwork ? 'Edit network configuration' : 'Select a network or create a new one'}
					</CardDescription>
				</CardHeader>
				<CardContent>
					{selectedNetwork ? (
						<NetworkDetail networkId={selectedNetwork} />
					) : (
						<p className="text-muted-foreground">Select a network from the list or create a new one.</p>
					)}
				</CardContent>
			</Card>
		</div>
	);
}

function UserManagement() {
	const [selectedNetwork, setSelectedNetwork] = useState<string | null>(null);

	return (
		<div className="grid gap-6 md:grid-cols-5">
			<Card className="md:col-span-2">
				<CardHeader>
					<CardTitle>Networks</CardTitle>
					<CardDescription>Select a network to manage users</CardDescription>
				</CardHeader>
				<CardContent>
					<NetworkList
						onNetworkSelect={setSelectedNetwork}
						selectedNetwork={selectedNetwork}
					/>
				</CardContent>
			</Card>

			<Card className="md:col-span-3">
				<CardHeader>
					<CardTitle>Network Users</CardTitle>
					<CardDescription>
						{selectedNetwork ? 'Manage users for this network' : 'Select a network to manage its users'}
					</CardDescription>
				</CardHeader>
				<CardContent>
					{selectedNetwork ? (
						<NetworkUsers networkId={selectedNetwork} />
					) : (
						<p className="text-muted-foreground">Select a network from the list to manage its users.</p>
					)}
				</CardContent>
			</Card>
		</div>
	);
}
