import {useEffect} from "react";
import {invoke} from "@tauri-apps/api/core";

const isTauri = typeof window !== "undefined" && "__TAURI_INTERNALS__" in window;

export const useZoomShortcuts = () => {
	useEffect(() => {
		if (!isTauri) return;

		const handleKeyDown = (event: KeyboardEvent) => {
			if (!event.ctrlKey && !event.metaKey) return;

			const key = event.key;

			if (key === "=" || key === "+") {
				event.preventDefault();
				invoke("zoom_in");
			} else if (key === "-") {
				event.preventDefault();
				invoke("zoom_out");
			} else if (key === "0") {
				event.preventDefault();
				invoke("zoom_reset");
			}
		};

		window.addEventListener("keydown", handleKeyDown);
		return () => window.removeEventListener("keydown", handleKeyDown);
	}, []);
};