
const endpoint = '/conversion';

// POST request to send .wav file to conversion endpoint
async function sendWavFile(wavFile, uuid) {
    const uploadUuid = uuid || getUuidFromWavFilename(wavFile.name);
    const formData = new FormData();
    formData.append('file', wavFile);

    let uploadEndpoint = endpoint;
    if (uploadUuid) {
        uploadEndpoint = `${endpoint}/${uploadUuid}`;
    }

    const response = await fetch(uploadEndpoint, {
        method: 'POST',
        body: formData
    });

    const json = await response.json();
    return json.uuid;
}

function getUuidFromWavFilename(filename) {
    const match = filename.match(/^([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})\.wav$/i);
    return match ? match[1] : null;
}

// PUT request to update conversion with uuid
async function updateConversion(uuid) {
    await fetch(`${endpoint}/${uuid}`, {
        method: 'PUT',
        body: JSON.stringify({
            status: 'processing'
        }),
        headers: {
            'Content-Type': 'application/json'
        }
    });
}

// GET request to listen for server-sent events
async function listenForEvents(uuid) {
    const eventSource = new EventSource(`${endpoint}/${uuid}/events`);

    eventSource.onmessage = function(event) {
        console.log(event.data);
        const progress = event.data;
        const lipsyncConversionProgressBar = document.getElementById('lipsyncConversionProgress');
        let linearProgress = mdc.linearProgress.MDCLinearProgress.attachTo(lipsyncConversionProgressBar);
        linearProgress.progress = progress;
        if (progress >= 1) {
            eventSource.close();
            updateResults();
        }
    };
}
