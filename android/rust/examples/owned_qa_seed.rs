use librqbit::{CreateTorrentOptions, ListenerOptions, Session, SessionOptions};
use std::{
    net::{Ipv4Addr, SocketAddr},
    path::PathBuf,
};

// QA-only local seeder. No DHT, trackers, LAN discovery or library persistence.
#[tokio::main]
async fn main() -> anyhow::Result<()> {
    tracing_subscriber::fmt()
        .with_env_filter("warn,librqbit::torrent_state::live=debug")
        .init();
    let file = PathBuf::from(
        std::env::args()
            .nth(1)
            .expect("owned fixture path required"),
    )
    .canonicalize()?;
    anyhow::ensure!(
        file.file_name().and_then(|s| s.to_str()) == Some("owned-large-fixture.mp4"),
        "only the owned QA fixture is allowed"
    );
    let session = Session::new_with_opts(
        file.parent().unwrap().to_path_buf(),
        SessionOptions {
            dht: None,
            disable_trackers: true,
            disable_local_service_discovery: true,
            ipv4_only: true,
            listen: Some(ListenerOptions {
                listen_addr: SocketAddr::from((Ipv4Addr::LOCALHOST, 16081)),
                ipv4_only: true,
                ..Default::default()
            }),
            ..Default::default()
        },
    )
    .await?;
    let (torrent, _handle) = session
        .create_and_serve_torrent(&file, CreateTorrentOptions::default())
        .await?;
    std::fs::write(file.with_extension("torrent"), torrent.as_bytes()?)?;
    println!(
        "OWNED_QA_SEED hash={} port=16081",
        torrent.info_hash().as_string()
    );
    std::future::pending::<()>().await;
    Ok(())
}
